package com.authcore.demo.client;

import com.authcore.demo.exception.AuthCoreException;
import com.authcore.demo.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Service
public class AuthCoreClient {

    private static final Logger log = LoggerFactory.getLogger(AuthCoreClient.class);

    private final WebClient webClient;

    public AuthCoreClient(WebClient authCoreWebClient) {
        this.webClient = authCoreWebClient;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> register(RegisterRequest request) {
        try {
            return webClient.post()
                    .uri("/register")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (WebClientResponseException e) {
            throw mapException("Registration failed", e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> login(LoginRequest request) {
        try {
            return webClient.post()
                    .uri("/login")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (WebClientResponseException e) {
            throw mapException("Login failed", e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> logout(String accessToken) {
        try {
            return webClient.post()
                    .uri("/logout")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (WebClientResponseException e) {
            throw mapException("Logout failed", e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> userInfo(String accessToken) {
        try {
            return webClient.get()
                    .uri("/userinfo")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (WebClientResponseException e) {
            throw mapException("Failed to fetch user info", e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> requestOtp(OtpRequest request) {
        try {
            return webClient.post()
                    .uri("/otp/request")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (WebClientResponseException e) {
            throw mapException("OTP request failed", e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> verifyOtp(OtpVerifyRequest request) {
        try {
            return webClient.post()
                    .uri("/otp/verify")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (WebClientResponseException e) {
            throw mapException("OTP verification failed", e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> resetPassword(PasswordResetRequest request) {
        try {
            return webClient.post()
                    .uri("/password/reset")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (WebClientResponseException e) {
            throw mapException("Password reset failed", e);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> health() {
        try {
            return webClient.get()
                    .uri("/health")
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (WebClientResponseException e) {
            throw mapException("Health check failed", e);
        }
    }

    private AuthCoreException mapException(String context, WebClientResponseException e) {
        String body = e.getResponseBodyAsString();
        log.error("{}: status={} body={}", context, e.getStatusCode(), body);
        HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.BAD_GATEWAY;
        }
        return new AuthCoreException(context + ": " + body, status);
    }
}
