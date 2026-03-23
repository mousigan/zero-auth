package com.zeroauth.ztna;

import com.zeroauth.dto.PolicyDecision;
import com.zeroauth.dto.PolicyEvaluationRequest;
import com.zeroauth.event.PolicyDecisionEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PolicyDecisionPoint {
    private final ResourcePolicy resourcePolicy;
    private final ApplicationEventPublisher publisher;

    public PolicyDecision evaluate(PolicyEvaluationRequest req) {
        List<String> reasons = new ArrayList<>();
        Map<String, Double> breakdown = new LinkedHashMap<>();

        if (!req.jwtValid()) {
            breakdown.put("jwt", 100.0);
            return new PolicyDecision(PolicyDecision.Decision.BLOCK, 100.0, List.of("Invalid JWT"), breakdown);
        }

        double behavioral = req.embeddingAnomalyScore() * 0.30;
        double drift = req.driftScore() * 100.0 * 0.20;
        double keystroke = req.keystrokeAnomalyScore() * 100.0 * 0.15;
        double device = req.deviceRisk();
        double network = req.networkRisk();
        double temporal = req.temporalRisk();
        double mtls = req.mtlsVerified() ? 0.0 : 25.0;
        double ensemble = 0.0;
        
        if (req.isolationForestScore() > 0.75 && req.embeddingAnomalyScore() > 65.0) {
            ensemble = 15.0;
            reasons.add("Ensemble agreement — both models flag high risk: +15");
        }

        double composite = Math.min(behavioral + drift + keystroke + device + network + temporal + mtls + ensemble, 100.0);

        int resourceThreshold = resourcePolicy.getThreshold(req.targetResource());
        if (composite > resourceThreshold && resourceThreshold < 55) {
            reasons.add("Sensitive resource threshold exceeded for: " + req.targetResource());
        }

        breakdown.put("behavioral", behavioral);
        breakdown.put("drift", drift);
        breakdown.put("keystroke", keystroke);
        breakdown.put("device", device);
        breakdown.put("network", network);
        breakdown.put("temporal", temporal);
        breakdown.put("mtls", mtls);
        breakdown.put("ensemble", ensemble);

        if (behavioral > 10) reasons.add(String.format("Behavioral anomaly: +%.1f", behavioral));
        if (drift > 5) reasons.add(String.format("Long-term drift: +%.1f", drift));
        if (device > 0) reasons.add(String.format("Device mismatch: +%.1f", device));
        if (network > 0) reasons.add(String.format("Unknown network: +%.1f", network));
        if (temporal > 0) reasons.add(String.format("Unusual hour: +%.1f", temporal));
        if (mtls > 0) reasons.add(String.format("No mTLS cert: +%.1f", mtls));

        PolicyDecision.Decision decision;
        if (composite < 25) decision = PolicyDecision.Decision.ALLOW;
        else if (composite < 55) decision = PolicyDecision.Decision.STEP_UP_MFA;
        else decision = PolicyDecision.Decision.BLOCK;

        PolicyDecision result = new PolicyDecision(decision, composite, reasons, breakdown);
        publisher.publishEvent(new PolicyDecisionEvent(this, req.userId(), result,
                req.request().getRemoteAddr(), req.targetResource()));
        return result;
    }
}
