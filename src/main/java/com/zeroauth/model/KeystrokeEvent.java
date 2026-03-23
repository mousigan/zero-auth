package com.zeroauth.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KeystrokeEvent {
    private String key;
    private long dwellMs;
    private long flightMs;
}
