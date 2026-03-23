package com.zeroauth.dto;

import lombok.Data;

@Data
public class MfaVerifyRequest {
    private String userId;
    private int totpCode;
}
