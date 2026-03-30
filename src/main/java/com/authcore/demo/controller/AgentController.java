package com.authcore.demo.controller;

import com.authcore.demo.client.AgentAuthService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final AgentAuthService agentAuthService;

    public AgentController(AgentAuthService agentAuthService) {
        this.agentAuthService = agentAuthService;
    }

    @GetMapping("/token")
    @PreAuthorize("hasRole('super_admin')")
    public Map<String, Object> getAgentToken() {
        String token = agentAuthService.getAccessToken();
        return Map.of("token", token, "message", "Agent token retrieved (cached)");
    }

    @GetMapping("/status")
    @PreAuthorize("hasAuthority('data:read')")
    public Map<String, Object> agentStatus() {
        return Map.of(
            "status", "authenticated",
            "message", "You are authenticated as an AI agent via client_credentials"
        );
    }
}
