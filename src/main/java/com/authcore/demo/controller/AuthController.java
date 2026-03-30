package com.authcore.demo.controller;

import com.authcore.demo.client.AuthCoreClient;
import com.authcore.demo.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthCoreClient authCoreClient;

    public AuthController(AuthCoreClient authCoreClient) {
        this.authCoreClient = authCoreClient;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        Map<String, Object> result = authCoreClient.register(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> result = authCoreClient.login(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Map<String, Object> result = authCoreClient.logout(token);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/otp/request")
    public ResponseEntity<Map<String, Object>> requestOtp(@RequestBody OtpRequest request) {
        Map<String, Object> result = authCoreClient.requestOtp(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<Map<String, Object>> verifyOtp(@RequestBody OtpVerifyRequest request) {
        Map<String, Object> result = authCoreClient.verifyOtp(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/password/reset")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody PasswordResetRequest request) {
        Map<String, Object> result = authCoreClient.resetPassword(request);
        return ResponseEntity.ok(result);
    }
}
