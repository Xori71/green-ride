package com.hua.greenride.core.service;

import com.hua.greenride.core.model.*;
import com.hua.greenride.core.port.RidePort;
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
        if (driver == null) return CreateRideResult.fail("User not found");
        if (driver.getStatus() != UserStatus.ACTIVE) return CreateRideResult.fail("Account is not active");
        if (driver.getRole() != UserRole.DRIVER) return CreateRideResult.fail("Only driver  can create rides");

        if (request.departure() == null || request.departure().isBlank()) return CreateRideResult.fail("Departure cannot be blank");
        if (request.destination() == null || request.destination().isBlank()) return CreateRideResult.fail("Destination cannot be blank");
        if (request.departureTime() == null || !request.departureTime().isAfter(Instant.now())) return CreateRideResult.fail("Departure time must be in the future");

        if (request.price() == null || request.price().compareTo(BigDecimal.ZERO) < 0) return CreateRideResult.fail("Price cannot be less than zero");
        if (request.totalSeats() == null || request.totalSeats() < MIN_SEATS || request.totalSeats() > MAX_SEATS) return CreateRideResult.fail("Invalid number of seats");

        long activeRides = rideRepository.countByDriverIdAndStatusIn(
                driverId, List.of(RideStatus.OPEN, RideStatus.FULL)
        );
        if (activeRides >= MAX_ACTIVE_RIDES) {
            return CreateRideResult.fail("Maximum active rides limit reached");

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
