package com.zeroauth.service;

import com.zeroauth.dto.CertificateIssuanceResult;
import com.zeroauth.model.DeviceCertificate;
import com.zeroauth.repository.DeviceCertificateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.GeneralNames;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigInteger;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CertificateIssuanceService {
    private final DeviceCertificateRepository repository;
    private final RedisTemplate<String, String> redisTemplate;

    @Value("${mtls.cert.validity.days:365}")
    private int validityDays;

    @Value("${mtls.ca.key.path:certs/ca.key}")
    private String caKeyPath;

    @Value("${mtls.ca.cert.path:certs/ca.crt}")
    private String caCertPath;

    public CertificateIssuanceResult issueCertificate(String userId, String deviceId, String email) {
        try {
            // Load CA Private Key
            PrivateKey caPrivateKey;
            try (PEMParser pemParser = new PEMParser(new FileReader(caKeyPath))) {
                Object obj = pemParser.readObject();
                JcaPEMKeyConverter converter = new JcaPEMKeyConverter().setProvider("BC");
                if (obj instanceof PEMKeyPair)
                    caPrivateKey = converter.getPrivateKey((PEMKeyPair) obj);
                else
                    caPrivateKey = converter.getPrivateKey((org.bouncycastle.asn1.pkcs.PrivateKeyInfo) obj);
            }

            // Load CA Cert
            X509Certificate caCert;
            try (PEMParser certParser = new PEMParser(new FileReader(caCertPath))) {
                X509CertificateHolder holder = (X509CertificateHolder) certParser.readObject();
                caCert = new JcaX509CertificateConverter().setProvider("BC").getCertificate(holder);
            }

            // Generate Device KeyPair
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(2048);
            KeyPair keyPair = kpg.generateKeyPair();

            // Build Certificate
            X500Name subject = new X500Name("CN=" + deviceId + ",O=ZeroAuth,C=IN");
            X500Name issuer = new JcaX509CertificateHolder(caCert).getSubject();
            BigInteger serial = new BigInteger(64, new SecureRandom());
            Date notBefore = new Date();
            Date notAfter = new Date(System.currentTimeMillis() + (long) validityDays * 86400000L);

            JcaX509v3CertificateBuilder certBuilder = new JcaX509v3CertificateBuilder(
                    issuer, serial, notBefore, notAfter, subject, keyPair.getPublic());

            GeneralName uriSAN = new GeneralName(GeneralName.uniformResourceIdentifier,
                    "zero-auth://user/" + userId + "/device/" + deviceId);
            GeneralName emailSAN = new GeneralName(GeneralName.rfc822Name, email);
            certBuilder.addExtension(Extension.subjectAlternativeName, false,
                    new GeneralNames(new GeneralName[] { uriSAN, emailSAN }));
            certBuilder.addExtension(Extension.basicConstraints, true, new BasicConstraints(false));

            ContentSigner signer = new JcaContentSignerBuilder("SHA256WithRSA")
                    .setProvider("BC").build(caPrivateKey);
            X509Certificate deviceCert = new JcaX509CertificateConverter()
                    .setProvider("BC").getCertificate(certBuilder.build(signer));

            // Fingerprint
            byte[] certBytes = deviceCert.getEncoded();
            byte[] fpBytes = MessageDigest.getInstance("SHA-256").digest(certBytes);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < fpBytes.length; i++) {
                if (i > 0)
                    sb.append(":");
                sb.append(String.format("%02X", fpBytes[i]));
            }
            String fingerprint = sb.toString();

            // Save to DB
            DeviceCertificate dc = new DeviceCertificate();
            dc.setUserId(userId);
            dc.setDeviceId(deviceId);
            dc.setCertificateFingerprint(fingerprint);
            dc.setCertificateSubject(subject.toString());
            dc.setCertificateSerial(serial.toString());
            dc.setExpiresAt(LocalDateTime.now().plusDays(validityDays));
            repository.save(dc);

            // Cache
            redisTemplate.opsForValue().set("cert:valid:" + fingerprint, userId, Duration.ofDays(validityDays + 1));

            // P12
            String p12Password = userId.substring(0, Math.min(4, userId.length())) + "-"
                    + deviceId.substring(0, Math.min(4, deviceId.length())) + "-cert";
            KeyStore p12 = KeyStore.getInstance("PKCS12");
            p12.load(null, null);
            p12.setKeyEntry("device-cert", keyPair.getPrivate(), p12Password.toCharArray(),
                    new Certificate[] { deviceCert, caCert });
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            p12.store(baos, p12Password.toCharArray());

            return new CertificateIssuanceResult(baos.toByteArray(), fingerprint, deviceId, serial.toString(),
                    LocalDateTime.now().plusDays(validityDays), p12Password);

        } catch (Exception e) {
            throw new RuntimeException("Cert issuance failed", e);
        }
    }

    public boolean hasValidCertificate(String userId, String deviceId) {
        return repository.findByUserIdAndDeviceId(userId, deviceId)
                .map(DeviceCertificate::isValid).orElse(false);
    }
}
