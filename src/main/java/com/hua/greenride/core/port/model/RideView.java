package com.hua.greenride.core.port.model;

import com.hua.greenride.core.model.RideStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record RideView (
        Long id,
        String departure,
        String destination,
        Instant departureTime,
        BigDecimal price,
        Integer availableSeats,
        Integer totalSeats,
        RideStatus status,
        Long driverId,
        String driverName,
        Instant createdAt
) {}
