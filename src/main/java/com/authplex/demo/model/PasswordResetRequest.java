package com.authplex.demo.model;

public record PasswordResetRequest(String email, String code, String newPassword) {}
