package com.zeroauth.mtls;

import com.zeroauth.dto.MtlsValidationResult;
import com.zeroauth.service.CertificateRevocationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.cert.*;
import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class MtlsCertificateExtractor {
    private final CertificateRevocationService revocationService;
    private final RedisTemplate<String, String> redisTemplate;

    public MtlsValidationResult validate(HttpServletRequest request) {
        X509Certificate clientCert = null;

        // Try Nginx Header
        String verifyHeader = request.getHeader("X-SSL-Client-Verify");
        if ("SUCCESS".equals(verifyHeader)) {
            String encodedPem = request.getHeader("X-SSL-Client-Cert");
            if (encodedPem != null) {
                try {
                    String pem = URLDecoder.decode(encodedPem, StandardCharsets.UTF_8);
                    CertificateFactory cf = CertificateFactory.getInstance("X.509");
                    clientCert = (X509Certificate) cf.generateCertificate(new ByteArrayInputStream(pem.getBytes()));
                } catch (Exception e) {
                }
            }
        }

        // Fallback
        if (clientCert == null) {
            X509Certificate[] certs = (X509Certificate[]) request
                    .getAttribute("jakarta.servlet.request.X509Certificate");
            if (certs == null || certs.length == 0)
                return MtlsValidationResult.failure(MtlsValidationResult.Status.NO_CERTIFICATE,
                        "No certificate presented");
            clientCert = certs[0];
        }

        try {
            clientCert.checkValidity();
        } catch (Exception e) {
            return MtlsValidationResult.failure(MtlsValidationResult.Status.CERT_EXPIRED, "Certificate expired");
        }

        // SAN URI extraction
        String userId = null;
        String deviceId = null;
        try {
            Collection<List<?>> sans = clientCert.getSubjectAlternativeNames();
            if (sans != null) {
                for (List<?> san : sans) {
                    if (Integer.valueOf(6).equals(san.get(0))) {
                        String uri = (String) san.get(1);
                        Matcher m = Pattern.compile("antigravity://user/([^/]+)/device/([^/]+)").matcher(uri);
                        if (m.find()) {
                            userId = m.group(1);
                            deviceId = m.group(2);
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
        }

        if (userId == null)
            return MtlsValidationResult.failure(MtlsValidationResult.Status.PARSE_ERROR, "No userId in SAN");

        // Fingerprint
        String fingerprint;
        try {
            byte[] fpBytes = MessageDigest.getInstance("SHA-256").digest(clientCert.getEncoded());
            StringBuilder sb = new StringBuilder();
            for (byte b : fpBytes) {
                if (sb.length() > 0)
                    sb.append(":");
                sb.append(String.format("%02X", b));
            }
            fingerprint = sb.toString();
        } catch (Exception e) {
            return MtlsValidationResult.failure(MtlsValidationResult.Status.PARSE_ERROR, "Fp computation failed");
        }

        if (revocationService.isRevoked(fingerprint))
            return MtlsValidationResult.failure(MtlsValidationResult.Status.CERT_REVOKED, "Revoked");

        String storedUserId = redisTemplate.opsForValue().get("cert:valid:" + fingerprint);
        if (storedUserId == null)
            return MtlsValidationResult.failure(MtlsValidationResult.Status.FINGERPRINT_NOT_FOUND, "Not registered");
        if (!storedUserId.equals(userId))
            return MtlsValidationResult.failure(MtlsValidationResult.Status.USER_MISMATCH, "User mismatch");

        return MtlsValidationResult.valid(userId, deviceId, fingerprint);
    }
}
