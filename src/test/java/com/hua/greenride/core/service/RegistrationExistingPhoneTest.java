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
public class RegistrationExistingPhoneTest {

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
    void userRegistration_givenExistingPhone_shouldFailWithoutSaving(){
        RegistrationRequest request = new RegistrationRequest("Ioannis", "Papadopoulos", "ipapadopoulos@gmail.com", "ipapadopoulos1234!", "+306912345678");

        when(userRepository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(phoneNumberValidator.validate(request.phoneNumber())).thenReturn(new PhoneNumberValidationResult(request.phoneNumber(), true, "MOBILE", request.phoneNumber(), null));
        when(userRepository.existsByPhoneNumber(request.phoneNumber())).thenReturn(true);

        RegistrationResult result = userRegistrationService.register(request);

        assertFalse(result.created());
        assertEquals("A user with this phone number has already been registered", result.failureReason());
        assertNull(result.personView());

        verify(phoneNumberValidator).validate(request.phoneNumber());
        verify(userRepository).existsByPhoneNumber(request.phoneNumber());
        verify(userRepository, never()).save(any());
        verifyNoInteractions(smsSender, userMapper, passwordHasher);
    }
}
