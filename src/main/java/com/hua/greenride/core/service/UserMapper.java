package com.hua.greenride.core.service;

import org.springframework.stereotype.Component;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.port.model.UserView;
import com.hua.greenride.core.service.model.AdminView;
import com.hua.greenride.core.service.model.DriverView;
import com.hua.greenride.core.service.model.PassengerView;

@Component
public class UserMapper {
    public UserView userToUserView(final User user) {
        if (user == null) {
            return null;
        }

        UserView userView;
        if (user.getRole() == UserRole.PASSENGER) {
            userView = new PassengerView(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getCreatedAt()
            );
        } else if (user.getRole() == UserRole.DRIVER) {
            userView = new DriverView(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getLicenseNumber(),
                user.getLicensePlate(),
                user.getCreatedAt()
            );
        } else if (user.getRole() == UserRole.ADMIN) {
            userView = new AdminView(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getCreatedAt()
            );
        } else {
            return null;
        }

        return userView;
    }
}
