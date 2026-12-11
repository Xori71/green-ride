package com.hua.greenride.core.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.model.UserStatus;
import com.hua.greenride.core.port.model.BanResult;
import com.hua.greenride.core.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {
    @Mock
    private UserRepository userRepository;

    private AdminUserService service;

    @BeforeEach
    void setUp() {
        service = new AdminUserService(userRepository);
    }

    private User userWithRole(UserRole role) {
        User user = new User();
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }

    @Test
    void adminCanBanPassenger() {
        User admin = userWithRole(UserRole.ADMIN);
        User passenger = userWithRole(UserRole.PASSENGER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.findById(2L)).thenReturn(Optional.of(passenger));

        BanResult result = service.ban(1L, 2L);

        assertTrue(result.done());
        assertEquals(UserStatus.BANNED, passenger.getStatus());
        verify(userRepository).save(passenger);
    }

    @Test
    void passengerCannotBanAnyone() {
        User notAnAdmin = userWithRole(UserRole.PASSENGER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(notAnAdmin));

        BanResult result = service.ban(1L, 2L);

        assertFalse(result.done());
        verify(userRepository, never()).save(any());
    }
}