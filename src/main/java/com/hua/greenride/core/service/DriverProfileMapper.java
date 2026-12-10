package com.hua.greenride.core.service;

import org.springframework.stereotype.Component;

import com.hua.greenride.core.model.DriverProfile;
import com.hua.greenride.core.service.model.DriverProfileView;

@Component
public class DriverProfileMapper {
    public DriverProfileView driverProfileToDriverProfileView(DriverProfile driverProfile) {
        return new DriverProfileView(
            driverProfile.getLicenseNumber(),
            driverProfile.getVehicleLicensePlate()
        );
    }
}
