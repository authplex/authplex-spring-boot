package com.authcore.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    WebClient authCoreWebClient(AuthCoreProperties props) {
        return WebClient.builder()
                .baseUrl(props.baseUrl())
                .defaultHeader("X-Tenant-ID", props.tenantId())
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
