package com.zeroauth.service;

import com.zeroauth.dto.AuthRequest;
import com.zeroauth.dto.AuthResponse;
import com.zeroauth.dto.RegisterRequest;
import com.zeroauth.dto.MfaVerifyRequest;
import com.zeroauth.model.User;
import com.zeroauth.repository.UserRepository;
import com.zeroauth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final TotpService totpService;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, String> redisTemplate;

    public AuthResponse register(RegisterRequest req) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalStateException("Email taken");
        }
        User user = new User();
        user.setEmail(req.getEmail());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setRole("ROLE_USER");
        user = userRepository.save(user);
        
        String token = jwtService.generateToken(user.getId().toString(), user.getEmail(), user.getRole());
        return new AuthResponse(token, false, user.getId().toString(), "Registered");
    }

    public AuthResponse login(AuthRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid password");
        }
        
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
        
        if (user.isMfaEnabled()) {
            String pendingToken = jwtService.generateToken(user.getId().toString(), user.getEmail(), user.getRole());
            redisTemplate.opsForValue().set("mfa:pending:" + user.getId(), pendingToken, Duration.ofMinutes(5));
            return new AuthResponse(null, true, user.getId().toString(), "MFA required");
        }
        
        String token = jwtService.generateToken(user.getId().toString(), user.getEmail(), user.getRole());
        return new AuthResponse(token, false, user.getId().toString(), "OK");
    }

    public AuthResponse verifyMfa(MfaVerifyRequest req) {
        String pending = redisTemplate.opsForValue().get("mfa:pending:" + req.getUserId());
        if (pending == null) {
            throw new IllegalStateException("No pending MFA session");
        }
        
        User user = userRepository.findById(UUID.fromString(req.getUserId())).orElseThrow();
        if (!totpService.verifyCode(user.getTotpSecret(), req.getTotpCode())) {
            throw new BadCredentialsException("Invalid TOTP code");
        }
        
        redisTemplate.delete("mfa:pending:" + req.getUserId());
        String token = jwtService.generateToken(user.getId().toString(), user.getEmail(), user.getRole());
        return new AuthResponse(token, false, user.getId().toString(), "OK");
    }

    public String setupMfa(String userId) {
        User user = userRepository.findById(UUID.fromString(userId)).orElseThrow();
        String secret = totpService.generateSecret();
        user.setTotpSecret(secret);
        userRepository.save(user);
        return totpService.getQrUrl(user.getEmail(), secret);
    }

    public boolean activateMfa(String userId, int code) {
        User user = userRepository.findById(UUID.fromString(userId)).orElseThrow();
        if (totpService.verifyCode(user.getTotpSecret(), code)) {
            user.setMfaEnabled(true);
            userRepository.save(user);
            return true;
        }
        return false;
    }
}
