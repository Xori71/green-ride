package com.hua.greenride.core.service.model;

import java.time.Instant;

import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.port.model.UserView;

public record PassengerView(
    Long id,
    String email,
    String firstName,
    String lastName,
    String phoneNumber,
    UserRole role,
    Instant createdAt
) implements UserView {}
