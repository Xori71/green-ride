package com.hua.greenride.core.port.model;

public record UserUpgradeRequest(
    String licenseNumber,
    String licencePlate
) {}
