package com.zeroauth.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BehaviorData {
    private double keystrokeSpeed;       // average keys per second
    private double mouseSpeed;           // pixels per second
    private long sessionDurationMs;
    private int requestsPerMinute;
    private String ipAddress;
    private String userAgent;
    private String deviceId;             // from frontend localStorage ag_device_id
    private String capturedAt;           // ISO-8601 timestamp string
    private List<KeystrokeEvent> keystrokeEvents; // may be empty list, never null
}
