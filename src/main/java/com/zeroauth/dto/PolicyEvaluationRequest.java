package com.zeroauth.dto;

import jakarta.servlet.http.HttpServletRequest;

public record PolicyEvaluationRequest(
    String userId,
    HttpServletRequest request,
    boolean jwtValid,
    boolean mtlsVerified,
    double embeddingAnomalyScore,
    double driftScore,
    double keystrokeAnomalyScore,
    double deviceRisk,
    double networkRisk,
    double temporalRisk,
    double isolationForestScore,   // -1.0 means unavailable
    String targetResource
) {}
