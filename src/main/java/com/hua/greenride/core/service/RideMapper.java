package com.hua.greenride.core.service;

import com.hua.greenride.core.model.Ride;
import com.hua.greenride.core.model.User;
import com.hua.greenride.core.port.model.RideView;
import org.springframework.stereotype.Component;

@Component
public class RideMapper {
    public RideView rideToRideView(final Ride ride) {
        if (ride == null) {
            return null;
        }

        final User driver = ride.getDriver();
        final Long driverId = (driver != null) ? driver.getId() : null;
        final String driverName = (driver != null) ? driver.getFirstName() + " " + driver.getLastName() : null;

        return new RideView(
                ride.getId(),
                ride.getDeparture(),
                ride.getDestination(),
                ride.getDepartureTime(),
                ride.getPrice(),
                ride.getAvailableSeats(),
                ride.getTotalSeats(),
                ride.getStatus(),
                driverId,
                driverName,
                ride.getCreatedAt()

        );
    }
}
