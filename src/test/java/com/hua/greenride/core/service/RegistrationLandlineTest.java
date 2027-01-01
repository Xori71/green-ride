package com.hua.greenride.core.service;

import com.hua.greenride.core.broker.SmsSender;
import com.hua.greenride.core.port.model.RegistrationRequest;
import com.hua.greenride.core.port.model.RegistrationResult;
import com.hua.greenride.core.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RegistrationLandlineTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SmsSender smsSender;

    @Mock
    private PasswordHasher passwordHasher;

    @Test
    void userRegistration_givenLandlineNumber_shouldFail(){
        // Used a real validator because a landline phone number is still a valid Greek phone number //
        UserRegistrationService userRegistrationService = new UserRegistrationService(new PhoneNumberValidator(), new UserMapper(), userRepository, smsSender, passwordHasher);
        RegistrationRequest registrationRequest = new RegistrationRequest("Ioannis", "Papadopoulos", "ipapadopoulos@gmail.com", "ipapadopoulos1234!", "+302101234567");
        RegistrationResult registrationResult = userRegistrationService.register(registrationRequest);

        assertFalse(registrationResult.created());
        assertEquals("Please enter a mobile phone number", registrationResult.failureReason());
        verify(userRepository, never()).save(any());
        verifyNoInteractions(smsSender, passwordHasher);
    }
}
