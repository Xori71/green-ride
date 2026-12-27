package com.hua.greenride.core.service;

import java.util.NoSuchElementException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.hua.greenride.core.model.UserStatus;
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
    private static final int EMAIL_MAX_LENGTH = 256;
    private static final Pattern p = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");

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

        if(email == null || email.isBlank()){
            return LoginResult.fail("Wrong credentials");
        }

        if(email.length() > EMAIL_MAX_LENGTH){
            return LoginResult.fail("Wrong credentials");
        }

        Matcher m = p.matcher(email);
        if(!m.matches()){
            return LoginResult.fail("Wrong credentials");
        }

        if(rawPassword == null || rawPassword.isBlank()){
            return LoginResult.fail("Wrong credentials");
        }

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

        if (user.getStatus() != UserStatus.ACTIVE){
            return LoginResult.fail("Account is not active");
        }

        UserView userView = userMapper.userToUserView(user);
        return LoginResult.success(userView);
    }
}
