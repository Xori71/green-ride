package com.hua.greenride.core.port.model;

public record RegistrationRequest(
    String firstName,
    String lastName,
    String email,
    String rawPassword,
    String phoneNumber
) {}
