package com.hua.greenride.config;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.model.UserStatus;
import com.hua.greenride.core.port.RidePort;
import com.hua.greenride.core.port.model.CreateRideRequest;
import com.hua.greenride.core.port.model.CreateRideResult;
import com.hua.greenride.core.repository.UserRepository;
import com.hua.greenride.core.service.PasswordHasher;

/* Fills the in-memory dev database with one account per role and a few rides,
   so every page can be tried without registering by hand after each restart.
   @Profile("dev") means Spring only creates this class in the dev profile,
   so it never runs in tests or in production */
@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(DevDataSeeder.class);

    // A fake password that only exists in the dev profile
    private static final String DEV_PASSWORD = "Passw0rd!";

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final RidePort ridePort;

    public DevDataSeeder(
        final UserRepository userRepository,
        final PasswordHasher passwordHasher,
        final RidePort ridePort
    ) {
        if (userRepository == null) throw new NullPointerException();
        if (passwordHasher == null) throw new NullPointerException();
        if (ridePort == null) throw new NullPointerException();

        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.ridePort = ridePort;
    }

    @Override
    public void run(final String... args) {
        if (userRepository.count() > 0) return;

        // Argon2 is slow on purpose, so the password is hashed once and shared by all dev users
        final String passwordHash = passwordHasher.hash(DEV_PASSWORD);

        userRepository.save(buildUser("Alex", "Admin", "admin@greenride.dev", "+306900000001", UserRole.ADMIN, passwordHash));
        userRepository.save(buildUser("Maria", "Passenger", "passenger@greenride.dev", "+306900000002", UserRole.PASSENGER, passwordHash));

        final User nikos = buildUser("Nikos", "Driver", "driver1@greenride.dev", "+306900000003", UserRole.DRIVER, passwordHash);
        nikos.setLicenseNumber("GR-1234567");
        nikos.setLicensePlate("IKA-1234");
        final User driver1 = userRepository.save(nikos);

        final User eleni = buildUser("Eleni", "Driver", "driver2@greenride.dev", "+306900000004", UserRole.DRIVER, passwordHash);
        eleni.setLicenseNumber("GR-7654321");
        eleni.setLicensePlate("ZXY-5678");
        final User driver2 = userRepository.save(eleni);

        // Rides go through the service, so the normal business rules apply to them too
        seedRide(driver1, "Athens", "Patras", 3, "12.00", 3);
        seedRide(driver1, "Athens", "Thessaloniki", 20, "25.00", 4);
        seedRide(driver1, "Patras", "Athens", 30, "12.50", 2);
        seedRide(driver2, "Thessaloniki", "Athens", 26, "25.00", 3);
        seedRide(driver2, "Athens", "Volos", 50, "15.00", 3);
        seedRide(driver2, "Volos", "Larissa", 70, "0.00", 1);

        LOGGER.info("Dev data ready. Password for every account is {}. Logins: admin@greenride.dev, "
            + "passenger@greenride.dev, driver1@greenride.dev, driver2@greenride.dev", DEV_PASSWORD);
    }

    private User buildUser(
        final String firstName,
        final String lastName,
        final String email,
        final String phoneNumber,
        final UserRole role,
        final String passwordHash
    ) {
        final User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        user.setPasswordHashed(passwordHash);
        return user;
    }

    private void seedRide(
        final User driver,
        final String departure,
        final String destination,
        final long hoursFromNow,
        final String price,
        final int seats
    ) {
        final CreateRideRequest request = new CreateRideRequest(
            departure,
            destination,
            Instant.now().plus(hoursFromNow, ChronoUnit.HOURS),
            new BigDecimal(price),
            seats
        );

        final CreateRideResult result = ridePort.createRide(driver.getId(), request);
        if (!result.created()) {
            LOGGER.warn("Could not seed the ride {} to {}: {}", departure, destination, result.failureReason());
        }
    }
}