package com.hua.greenride.core.service;

import com.hua.greenride.core.port.model.RegistrationRequest;
import com.hua.greenride.core.port.model.RegistrationResult;
import com.hua.greenride.core.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.hua.greenride.core.broker.SmsSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RegistrationExistingEmailTest {

    @Mock
    private PhoneNumberValidator phoneNumberValidator;

    @Mock
    private SmsSender smsSender;

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private UserRegistrationService userRegistrationService;

    @Test
    void userRegistration_givenExistingEmail_shouldFailWithoutSaving(){
        RegistrationRequest request = new RegistrationRequest("Ioannis", "Papadopoulos", "ipapadopoulos@gmail.com", "ipapadopoulos1234!", "+306912345678");

        when(userRepository.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        RegistrationResult result = userRegistrationService.register(request);

        assertFalse(result.created());
        assertEquals("A user with this email has already been registered", result.failureReason());
        assertNull(result.personView());

        verifyNoInteractions(phoneNumberValidator, smsSender, userMapper, passwordHasher);
        verify(userRepository, never()).save(any());
    }
}
