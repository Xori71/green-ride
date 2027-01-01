package com.hua.greenride.core.service;

import com.hua.greenride.core.port.model.PhoneNumberValidationResult;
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
public class RegistrationInvalidPhoneTest {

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
    void userRegistration_givenInvalidPhone_shouldFail(){
        RegistrationRequest request = new RegistrationRequest("Ioannis", "Papadopoulos", "ipapadopoulos@gmail.com", "ipapadopoulos1234!", "+30691234567");

        when(userRepository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(phoneNumberValidator.validate(request.phoneNumber())).thenReturn(new PhoneNumberValidationResult(request.phoneNumber(), false, null, null, "Phone number is invalid"));

        RegistrationResult result = userRegistrationService.register(request);

        assertFalse(result.created());
        assertEquals("Phone number is invalid", result.failureReason());
        assertNull(result.personView());

        verify(userRepository, never()).save(any());
        verifyNoInteractions(smsSender, userMapper, passwordHasher);
    }
}
