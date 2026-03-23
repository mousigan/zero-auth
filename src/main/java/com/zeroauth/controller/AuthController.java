package com.zeroauth.controller;

import com.zeroauth.dto.*;
import com.zeroauth.security.JwtService;
import com.zeroauth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(201).body(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/verify-mfa")
    public ResponseEntity<AuthResponse> verifyMfa(@RequestBody MfaVerifyRequest req) {
        return ResponseEntity.ok(authService.verifyMfa(req));
    }

    @PostMapping("/mfa/setup")
    public ResponseEntity<Map<String, String>> setupMfa() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        String url = authService.setupMfa(userId);
        Map<String, String> response = new HashMap<>();
        response.put("qrUrl", url);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/mfa/activate")
    public ResponseEntity<Map<String, Boolean>> activateMfa(@RequestBody Map<String, Integer> body) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        boolean result = authService.activateMfa(userId, body.get("code"));
        Map<String, Boolean> response = new HashMap<>();
        response.put("activated", result);
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.status(400).body(errors);
    }

    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<Map<String, String>> handleAuthErrors(Exception ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        return ResponseEntity.status(401).body(response);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleConflict(IllegalStateException ex) {
        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        return ResponseEntity.status(409).body(response);
    }
}
