package com.zeroauth.event;

import com.zeroauth.dto.PolicyDecision;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class PolicyDecisionEvent extends ApplicationEvent {
    private final String userId;
    private final PolicyDecision decision;
    private final String ipAddress;
    private final String targetResource;

    public PolicyDecisionEvent(Object source, String userId, PolicyDecision decision, String ipAddress, String targetResource) {
        super(source);
        this.userId = userId;
        this.decision = decision;
        this.ipAddress = ipAddress;
        this.targetResource = targetResource;
    }
}
