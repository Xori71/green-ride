package com.hua.greenride.core.service.model;

public record PasswordDetails(
    String hashedPassword,
    String salt
) {}
