package com.zeroauth.service;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import org.springframework.stereotype.Service;

@Service
public class TotpService {
    public String generateSecret() {
        return new GoogleAuthenticator().createCredentials().getKey();
    }

    public String getQrUrl(String email, String secret) {
        return "otpauth://totp/AntiGravity:" + email
                + "?secret=" + secret + "&issuer=AntiGravity";
    }

    public boolean verifyCode(String secret, int code) {
        GoogleAuthenticator gAuth = new GoogleAuthenticator();
        return gAuth.authorize(secret, code);
    }
}
