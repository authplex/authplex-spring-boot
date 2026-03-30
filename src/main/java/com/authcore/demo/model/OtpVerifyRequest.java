package com.authcore.demo.model;

public record OtpVerifyRequest(String email, String code) {}
