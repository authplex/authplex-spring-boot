package com.authcore.demo.model;

public record PasswordResetRequest(String email, String code, String newPassword) {}
