package com.authcore.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "authcore")
public record AuthCoreProperties(
        String baseUrl,
        String tenantId,
        String clientId,
        String clientSecret
) {}
