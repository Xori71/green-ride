package com.hua.greenride.core.service;

import org.springframework.stereotype.Component;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.port.model.UserView;
import com.hua.greenride.core.service.model.AdminView;
import com.hua.greenride.core.service.model.DriverProfileView;
import com.hua.greenride.core.service.model.DriverView;
import com.hua.greenride.core.service.model.PassengerView;

@Component
public class UserMapper {
    public UserView userToUserView(final User user) {
        if (user == null) {
            throw new IllegalArgumentException();
        }

        if (user.getRole() == UserRole.PASSENGER) {
            return new PassengerView(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getCreatedAt()
            );

        } else if (user.getRole() == UserRole.ADMIN) {
            return new AdminView(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getCreatedAt()
            );
        } else {
            throw new IllegalArgumentException();
        }
    }

    public UserView userToUserView(final User user, final DriverProfileView driverProfileView) {
        if (user == null || driverProfileView == null) {
            throw new IllegalArgumentException();
        }

        return new DriverView(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getPhoneNumber(),
            driverProfileView,
            user.getRole(),
            user.getCreatedAt()
        );
    }
}
