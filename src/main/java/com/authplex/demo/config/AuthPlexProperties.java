package com.authplex.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "authplex")
public record AuthPlexProperties(
        String baseUrl,
        String tenantId,
        String clientId,
        String clientSecret
) {}
