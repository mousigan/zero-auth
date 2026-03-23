package com.zeroauth.filter;

import com.zeroauth.dto.MtlsValidationResult;
import com.zeroauth.mtls.MtlsCertificateExtractor;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class MtlsPreAuthFilter extends OncePerRequestFilter {
    private final MtlsCertificateExtractor extractor;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return List.of("/auth/mtls/enroll", "/auth/mtls/status", "/auth/register",
                       "/auth/login", "/auth/verify-mfa", "/actuator/health").contains(path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        MtlsValidationResult r = extractor.validate(request);
        if (r.status() == MtlsValidationResult.Status.VALID) {
            request.setAttribute("mtls.userId", r.userId());
            request.setAttribute("mtls.deviceId", r.deviceId());
            request.setAttribute("mtls.fingerprint", r.fingerprint());
            filterChain.doFilter(request, response);
        } else {
            log.warn("mTLS BLOCK status={} reason={}", r.status(), r.failReason());
            int httpStatus = (r.status() == MtlsValidationResult.Status.CERT_EXPIRED) ? 401 : 403;
            response.setStatus(httpStatus);
            response.setContentType("application/json");
            String body = r.status() == MtlsValidationResult.Status.CERT_EXPIRED 
                ? "{\"error\":\"CERT_EXPIRED\",\"action\":\"re-enroll\"}"
                : String.format("{\"error\":\"mTLS_FAILURE\",\"code\":\"%s\",\"reason\":\"%s\"}", r.status(), r.failReason());
            response.getWriter().write(body);
        }
    }
}
