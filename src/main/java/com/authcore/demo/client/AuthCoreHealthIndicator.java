package com.authcore.demo.client;

import org.springframework.boot.actuate.health.AbstractHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AuthCoreHealthIndicator extends AbstractHealthIndicator {

    private final AuthCoreClient authCoreClient;

    public AuthCoreHealthIndicator(AuthCoreClient authCoreClient) {
        super("AuthCore health check failed");
        this.authCoreClient = authCoreClient;
    }

    @Override
    protected void doHealthCheck(Health.Builder builder) {
        try {
            Map<String, Object> response = authCoreClient.health();
            builder.up()
                    .withDetails(response);
        } catch (Exception e) {
            builder.down()
                    .withException(e);
        }
    }
}
