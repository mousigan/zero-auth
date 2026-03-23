package com.zeroauth.dto;

import java.util.List;
import java.util.Map;

public record PolicyDecision(
    Decision decision,
    double compositeScore,
    List<String> reasons,
    Map<String, Double> signalBreakdown
) {
    public enum Decision { ALLOW, STEP_UP_MFA, BLOCK }
}
