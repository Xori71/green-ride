package com.hua.greenride.core.service;

import com.hua.greenride.core.model.*;
import com.hua.greenride.core.port.RidePort;
import com.hua.greenride.core.port.model.CreateRideError;
import com.hua.greenride.core.port.model.CreateRideRequest;
import com.hua.greenride.core.port.model.CreateRideResult;
import com.hua.greenride.core.port.model.RideView;
import com.hua.greenride.core.repository.RideRepository;
import com.hua.greenride.core.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;


@Service
public class RideService implements RidePort {
    private static final int MIN_SEATS = 1;
    private static final int MAX_SEATS = 1000;
    private static final int MAX_ACTIVE_RIDES = 3;
    private static final int MAX_PLACE_CHAR_LENGTH = 255;
    private static final BigDecimal MAX_PRICE = new BigDecimal("1000"); // Big Decimal since request.price() is a BigDecimal //

    private final RideRepository rideRepository;
    private final UserRepository userRepository;
    private final RideMapper rideMapper;



    public RideService(final RideRepository rideRepository, final UserRepository userRepository, final RideMapper rideMapper) {
        if (rideRepository == null) throw new NullPointerException();
        if (userRepository == null) throw new NullPointerException();
        if (rideMapper == null) throw new NullPointerException();

        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
        this.rideMapper = rideMapper;
    }

    @Override
    @Transactional
    public CreateRideResult createRide(long driverId, CreateRideRequest request) {
        if (request == null) throw new NullPointerException();
        User driver = userRepository.findById(driverId).orElse(null);
        if (driver == null) return CreateRideResult.fail(CreateRideError.NOT_ALLOWED,"User not found");
        if (driver.getStatus() != UserStatus.ACTIVE) return CreateRideResult.fail(CreateRideError.NOT_ALLOWED, "Account is not active");
        if (driver.getRole() != UserRole.DRIVER) return CreateRideResult.fail(CreateRideError.NOT_ALLOWED, "Only drivers can create rides");

        if (request.departure() == null || request.departure().isBlank()) return CreateRideResult.fail(CreateRideError.INVALID_INPUT, "Departure cannot be blank");
        if (request.destination() == null || request.destination().isBlank()) return CreateRideResult.fail(CreateRideError.INVALID_INPUT, "Destination cannot be blank");
        if (request.departure().length() > MAX_PLACE_CHAR_LENGTH || request.destination().length() > MAX_PLACE_CHAR_LENGTH) return CreateRideResult.fail(CreateRideError.INVALID_INPUT, "Departure and Destination cannot be larger than 255 characters.");
        if (request.departureTime() == null || !request.departureTime().isAfter(Instant.now())) return CreateRideResult.fail(CreateRideError.INVALID_INPUT, "Departure time must be in the future");

        if (request.price() == null || request.price().compareTo(BigDecimal.ZERO) < 0) return CreateRideResult.fail(CreateRideError.INVALID_INPUT, "Price cannot be less than zero");
        if (request.price().compareTo(MAX_PRICE) > 0) return CreateRideResult.fail(CreateRideError.INVALID_INPUT, "Prica cannot be more than 1000.");
        if (request.totalSeats() == null || request.totalSeats() < MIN_SEATS || request.totalSeats() > MAX_SEATS) return CreateRideResult.fail(CreateRideError.INVALID_INPUT, "Invalid number of seats");

        long activeRides = rideRepository.countByDriverIdAndStatusIn(
                driverId, List.of(RideStatus.OPEN, RideStatus.FULL)
        );
        if (activeRides >= MAX_ACTIVE_RIDES) {
            return CreateRideResult.fail(CreateRideError.LIMIT_REACHED, "Maximum active rides limit reached");

        }

        Ride ride = new Ride();
        ride.setDeparture(request.departure());
        ride.setDestination(request.destination());
        ride.setDepartureTime(request.departureTime());
        ride.setPrice(request.price());
        ride.setTotalSeats(request.totalSeats());
        ride.setAvailableSeats(request.totalSeats());
        ride.setStatus(RideStatus.OPEN);
        ride.setDriver(driver);
        Ride saved = rideRepository.save(ride);
        return CreateRideResult.success(rideMapper.rideToRideView(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RideView> getAvailableRides(final Pageable pageable){
        if (pageable == null) throw new NullPointerException();
        return rideRepository
                .findByStatusAndAvailableSeatsGreaterThan(RideStatus.OPEN, 0, pageable)
                .map(rideMapper::rideToRideView);

    }

    @Override
    @Transactional(readOnly = true)
    public Page<RideView> getDriverRides(final long driverId,final Pageable pageable){
        if (pageable == null) throw new NullPointerException();
        return rideRepository
                .findByDriverId(driverId, pageable)
                .map(rideMapper::rideToRideView);
    }

}
