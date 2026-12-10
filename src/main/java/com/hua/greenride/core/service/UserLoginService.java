package com.hua.greenride.core.service;

import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.hua.greenride.core.model.DriverProfile;
import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.port.LoginPort;
import com.hua.greenride.core.port.model.LoginRequest;
import com.hua.greenride.core.port.model.LoginResult;
import com.hua.greenride.core.port.model.UserView;
import com.hua.greenride.core.repository.DriverProfileRepository;
import com.hua.greenride.core.repository.UserRepository;
import com.hua.greenride.core.service.model.DriverProfileView;
import com.password4j.BadParametersException;

@Service
public class UserLoginService implements LoginPort {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserLoginService.class);
    private final UserRepository userRepository;
    private final DriverProfileRepository driverProfileRepository;
    private final PasswordHasher passwordHasher;
    private final UserMapper userMapper;
    private final DriverProfileMapper driverProfileMapper;

    public UserLoginService(
        final UserRepository userRepository,
        final DriverProfileRepository driverProfileRepository,
        final PasswordHasher passwordHasher,
        final UserMapper userMapper,
        final DriverProfileMapper driverProfileMapper
    ) {
        if (userRepository == null) throw new NullPointerException();
        if (driverProfileRepository == null) throw new NullPointerException();
        if (passwordHasher == null) throw new NullPointerException();
        if (userMapper == null) throw new NullPointerException();
        if (driverProfileMapper == null) throw new NullPointerException();

        this.userRepository = userRepository;
        this.driverProfileRepository = driverProfileRepository;
        this.passwordHasher = passwordHasher;
        this.userMapper = userMapper;
        this.driverProfileMapper = driverProfileMapper;
    }

    public LoginResult login(final LoginRequest loginRequest) {
        if (loginRequest == null) throw new NullPointerException();

        final String email = loginRequest.email();
        final String rawPassword = loginRequest.rawPassword();

        final User user;
        try {
            user = userRepository.findByEmailIgnoreCase(email).get();
        } catch (NoSuchElementException nsee) {
            return LoginResult.fail("Wrong credentials");
        }

        final String hashedPassword;
        final String passwordSalt = user.getPasswordSalt();
        try {
            hashedPassword = passwordHasher.hash(rawPassword, passwordSalt).hashedPassword();
            if (!hashedPassword.equals(user.getPasswordHashed())) {
                return LoginResult.fail("Wrong credentials");
            }
        } catch (BadParametersException bpe) {
            LOGGER.error("Bad arguments passed to hasher config");
            return LoginResult.fail("Internal server error");
        }

        DriverProfile driverProfile = null;
        DriverProfileView driverProfileView = null;
        try {
            if (user.getRole() == UserRole.DRIVER) {
                driverProfile = driverProfileRepository.findById(user.getId()).get();
                driverProfileView = driverProfileMapper.driverProfileToDriverProfileView(driverProfile);
            }
        } catch (NoSuchElementException nsee) {
            // If user is a driver but their driver profile cannot be resolved,
            // let then log in as a passenger and have them contact support or
            // something. If they are lucky, it was only a momentary error and
            // the next login will work correctly.
            user.setRole(UserRole.PASSENGER);
        }


        UserView userView;
        try {
            if (user.getRole() == UserRole.DRIVER && driverProfile != null) {
                userView = userMapper.userToUserView(user, driverProfileView);
            } else {
                userView = userMapper.userToUserView(user);
            }
        } catch (IllegalArgumentException iae) {
            return LoginResult.fail("Internal server error");
        }
        return LoginResult.success(userView);
    }
}
