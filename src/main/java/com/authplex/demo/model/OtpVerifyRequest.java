package com.authplex.demo.model;

public record OtpVerifyRequest(String email, String code) {}
