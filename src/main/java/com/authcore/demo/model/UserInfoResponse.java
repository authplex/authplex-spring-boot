package com.authcore.demo.model;

import java.util.List;

public record UserInfoResponse(
        String sub,
        String email,
        String name,
        List<String> roles,
        List<String> permissions
) {}
