package com.hua.greenride.core.service;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.model.UserStatus;
import com.hua.greenride.core.port.model.LoginRequest;
import com.hua.greenride.core.port.model.LoginResult;
import com.hua.greenride.core.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserLoginServiceTest {

    private static final String email = "ipapadopoulos@gmail.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private UserLoginService userLoginService;

    @BeforeEach
    void setUp(){
        userLoginService = new UserLoginService(userRepository, passwordHasher, new UserMapper());
    }

    private LoginResult loginWithStatus(UserStatus userStatus){
        User user = new User();
        user.setEmail(email);
        user.setPasswordHashed("stored-hash");
        user.setRole(UserRole.PASSENGER);
        user.setStatus(userStatus);

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(passwordHasher.check("correct-password", "stored-hash")).thenReturn(true);

        return userLoginService.login(new LoginRequest(email, "correct-password"));
    }

    @Test
    void bannedUserCantLogIn(){
        LoginResult loginResult = loginWithStatus(UserStatus.BANNED);

        assertFalse(loginResult.loggedin());
        assertEquals("Account is not active", loginResult.failureReason());
        assertNull(loginResult.userView());
    }

    @Test
    void activeUserCanLogIn(){
        LoginResult loginResult = loginWithStatus(UserStatus.ACTIVE);

        assertTrue(loginResult.loggedin());
        assertNotNull(loginResult.userView());
    }
}
