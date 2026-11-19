package com.hua.greenride.core.port.model;

public record LoginRequest(
    String email,
    String rawPassword
) {}
