package com.hua.greenride.core.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.port.model.UserView;
import com.hua.greenride.core.repository.UserRepository;

@Service
public class UserViewService {
    private final UserMapper userMapper;
    private final UserRepository userRepository;

    public UserViewService(
        final UserMapper userMapper,
        final UserRepository userRepository
    ) {
        if (userMapper == null) throw new NullPointerException();
        if (userRepository == null) throw new NullPointerException();

        this.userMapper = userMapper;
        this.userRepository = userRepository;
    }

    public UserView getUserView(String userIdentifier) {
        final Optional<User> result = userRepository.findByEmailIgnoreCase(userIdentifier);
        if (result.isEmpty()) {
            return null;
        }

        final User user = result.get();
        final UserView userView = userMapper.userToUserView(user);
        return userView;
    }
}
