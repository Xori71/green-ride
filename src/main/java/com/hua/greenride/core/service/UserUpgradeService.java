package com.hua.greenride.core.service;

import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.port.model.UserUpgradeResult;
import com.hua.greenride.core.repository.UserRepository;

@Service
public class UserUpgradeService {
    private final UserRepository userRepository;

    public UserUpgradeService(final UserRepository userRepository) {
        if (userRepository == null) throw new NullPointerException();

        this.userRepository = userRepository;
    }

    public UserUpgradeResult upgrade(final String licenseNumber, final String licensePlate, final long userId) {
        // Saddest excuse for a plate validator. Can't even call it that, really.
        // There is a validator package on GitHub, but you install it through npm
        // and I ain't doing that on a public server, lmaoooooooooooooooooooooooo
        boolean matches = Pattern.matches("^[A-Z0-9]{3,9}$", licensePlate);
        if (!matches) {
            return UserUpgradeResult.fail();
        }
        matches = Pattern.matches("^[A-Za-z0-9]{6,16}$", licenseNumber);
        if (!matches) {
            return UserUpgradeResult.fail();
        }

        final Optional<User> result = userRepository.findById(userId);
        User user;
        if (result.isEmpty()) {
            return UserUpgradeResult.fail();
        } else {
            user = result.get();
        }

        user.setLicensePlate(licensePlate);
        user.setLicenseNumber(licenseNumber);
        user.setRole(UserRole.DRIVER);
        user = userRepository.save(user);

        return UserUpgradeResult.ok();
    }
}
