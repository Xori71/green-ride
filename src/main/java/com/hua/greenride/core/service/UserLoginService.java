package com.hua.greenride.core.service;

import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.port.LoginPort;
import com.hua.greenride.core.port.model.LoginRequest;
import com.hua.greenride.core.port.model.LoginResult;
import com.hua.greenride.core.port.model.UserView;
import com.hua.greenride.core.repository.UserRepository;

@Service
public class UserLoginService implements LoginPort {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final UserMapper userMapper;

    public UserLoginService(
        final UserRepository userRepository,
        final PasswordHasher passwordHasher,
        final UserMapper userMapper
    ) {
        if (userRepository == null) throw new NullPointerException();
        if (passwordHasher == null) throw new NullPointerException();
        if (userMapper == null) throw new NullPointerException();

        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.userMapper = userMapper;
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

        boolean matches = passwordHasher.check(rawPassword, user.getPasswordHashed());
        if (!matches) {
            return LoginResult.fail("Wrong credentials");
        }

        UserView userView = userMapper.userToUserView(user);
        return LoginResult.success(userView);
    }
}
