package com.authcore.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> getProfile(@AuthenticationPrincipal Jwt jwt) {
        Map<String, Object> profile = new HashMap<>();
        profile.put("sub", jwt.getSubject());
        profile.put("email", jwt.getClaimAsString("email"));
        profile.put("name", jwt.getClaimAsString("name"));
        profile.put("roles", jwt.getClaimAsStringList("roles"));
        profile.put("permissions", jwt.getClaimAsStringList("permissions"));
        profile.put("tenant_id", jwt.getClaimAsString("tid"));
        profile.put("issued_at", jwt.getIssuedAt());
        profile.put("expires_at", jwt.getExpiresAt());
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/permissions")
    public ResponseEntity<Map<String, Object>> getPermissions(@AuthenticationPrincipal Jwt jwt) {
        List<String> permissions = jwt.getClaimAsStringList("permissions");
        if (permissions == null) {
            permissions = Collections.emptyList();
        }
        return ResponseEntity.ok(Map.of("permissions", permissions));
    }
}
