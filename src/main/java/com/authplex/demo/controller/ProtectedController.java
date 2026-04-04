package com.authplex.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/protected")
public class ProtectedController {

    @GetMapping("/data")
    @PreAuthorize("hasAuthority('data:read')")
    public ResponseEntity<Map<String, Object>> readData(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(Map.of(
                "message", "You have read access to protected data",
                "user", jwt.getSubject(),
                "timestamp", Instant.now().toString()
        ));
    }

    @PostMapping("/data")
    @PreAuthorize("hasAuthority('data:write')")
    public ResponseEntity<Map<String, Object>> writeData(@RequestBody Map<String, Object> payload,
                                                          @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(Map.of(
                "message", "Data written successfully",
                "user", jwt.getSubject(),
                "payload", payload,
                "timestamp", Instant.now().toString()
        ));
    }
}
