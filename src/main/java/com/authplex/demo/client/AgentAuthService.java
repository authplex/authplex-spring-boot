package com.authplex.demo.client;

import com.authplex.demo.config.AuthPlexProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;

/**
 * Service for AI agent / M2M authentication via AuthPlex.
 * Uses client_credentials grant to obtain JWTs for service-to-service calls.
 */
@Service
public class AgentAuthService {
    private final WebClient webClient;
    private final AuthPlexProperties properties;
    private String cachedToken;
    private long tokenExpiry;

    public AgentAuthService(WebClient authCoreWebClient, AuthPlexProperties properties) {
        this.webClient = authCoreWebClient;
        this.properties = properties;
    }

    /**
     * Get a valid access token for M2M calls.
     * Caches the token and refreshes 5 minutes before expiry.
     */
    public synchronized String getAccessToken() {
        if (cachedToken != null && System.currentTimeMillis() < tokenExpiry - 300_000) {
            return cachedToken;
        }

        Map<String, Object> response = webClient.post()
            .uri("/token")
            .header("Content-Type", "application/x-www-form-urlencoded")
            .bodyValue("grant_type=client_credentials&client_id=" + properties.clientId()
                + "&client_secret=" + properties.clientSecret()
                + "&scope=data:read data:write")
            .retrieve()
            .bodyToMono(Map.class)
            .block();

        cachedToken = (String) response.get("access_token");
        int expiresIn = (int) response.get("expires_in");
        tokenExpiry = System.currentTimeMillis() + (expiresIn * 1000L);

        return cachedToken;
    }

    /**
     * Create a WebClient that auto-injects the agent's bearer token.
     */
    public WebClient.Builder authenticatedClient(String baseUrl) {
        return WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeaders(headers -> headers.setBearerAuth(getAccessToken()));
    }
}
