package com.zeroauth.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroauth.dto.BehaviorData;
import com.zeroauth.dto.PolicyDecision;
import com.zeroauth.dto.PolicyEvaluationRequest;
import com.zeroauth.security.JwtService;
import com.zeroauth.service.*;
import com.zeroauth.ztna.PolicyDecisionPoint;
import com.zeroauth.ztna.SessionWindowEvaluator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Slf4j
public class ContinuousAuthenticationFilter extends OncePerRequestFilter {
    @Autowired @Lazy private JwtService jwtService;
    @Autowired @Lazy private BehaviorEmbeddingService behaviorEmbeddingService;
    @Autowired @Lazy private BehaviorProfileService behaviorProfileService;
    @Autowired @Lazy private RiskEngineService riskEngineService;
    @Autowired @Lazy private DevicePostureService devicePostureService;
    @Autowired @Lazy private NetworkContextService networkContextService;
    @Autowired @Lazy private TemporalPatternService temporalPatternService;
    @Autowired @Lazy private IsolationForestClient isolationForestClient;
    @Autowired @Lazy private PolicyDecisionPoint pdp;
    @Autowired @Lazy private SessionWindowEvaluator sessionEvaluator;
    @Autowired @Lazy private ObjectMapper objectMapper;
    @Autowired @Lazy private RedisTemplate<String, String> redisTemplate;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String userId = (String) request.getAttribute("mtls.userId");
        String jwtUserId = jwtService.extractUserId(request.getHeader("Authorization").substring(7));
        
        // 1. Dual-Binding Check
        if (userId == null || !userId.equals(jwtUserId)) {
            log.error("DUAL-BINDING FAILURE: mtls.userId={} != jwt.userId={}", userId, jwtUserId);
            writeJson(response, 403, Map.of("error", "DUAL_BINDING_FAILURE", "reason", "Certificate/JWT mismatch"));
            return;
        }

        // 2. Behavior Extraction
        String behaviorHeader = request.getHeader("X-Behavior-Data");
        if (behaviorHeader == null) {
            log.warn("Missing behavior data for user {}", userId);
            filterChain.doFilter(request, response);
            return;
        }

        try {
            byte[] decoded = Base64.getDecoder().decode(behaviorHeader);
            com.zeroauth.model.BehaviorData data = objectMapper.readValue(decoded, com.zeroauth.model.BehaviorData.class);
            
            // 3. Signal Capture
            float[] embedding = behaviorEmbeddingService.analyzeAndStore(userId, data);
            double anomaly = behaviorEmbeddingService.getAnomalyScore(userId, data);
            double drift = behaviorProfileService.getDriftScore(userId, embedding);
            double keystroke = riskEngineService.getLastKeystrokeScore();
            double posture = devicePostureService.checkPosture(userId, request);
            double network = networkContextService.getNetworkRisk(userId, request.getRemoteAddr());
            double temporal = temporalPatternService.getTemporalRisk(userId);
            double isolationScore = isolationForestClient.getScoreSync(userId, data);

            // 4. Policy Decision
            PolicyEvaluationRequest evalReq = new PolicyEvaluationRequest(
                userId, request, true, true, anomaly, drift, keystroke, 
                posture, network, temporal, isolationScore, request.getRequestURI()
            );

            PolicyDecision decision = pdp.evaluate(evalReq);

            if (decision.decision() == PolicyDecision.Decision.BLOCK) {
                log.warn("BLOCKING request for user {} due to high composite risk ({})", userId, decision.compositeScore());
                writeJson(response, 403, decision);
                return;
            }

            if (decision.decision() == PolicyDecision.Decision.STEP_UP_MFA) {
                log.info("STEP-UP MFA required for user {} (score {})", userId, decision.compositeScore());
                writeJson(response, 401, Map.of("error", "STEP_UP_MFA_REQUIRED", "details", decision));
                return;
            }

            // 5. Allow & Inject headers
            response.setHeader("X-ZA-Risk-Score", String.valueOf(decision.compositeScore()));
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            log.error("Context evaluation failed", e);
            filterChain.doFilter(request, response);
        }
    }

    private void writeJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
