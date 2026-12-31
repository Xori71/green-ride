package com.hua.greenride.core.port.model;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateRideRequest(
        String departure,
        String destination,
        Instant departureTime,
        BigDecimal price,
        Integer totalSeats
) {}
