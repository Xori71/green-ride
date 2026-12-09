package com.hua.greenride.web.ui;

import com.hua.greenride.core.port.model.RegistrationRequest;
import com.hua.greenride.core.service.UserRegistrationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.ui.ExtendedModelMap;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
public class RegistrationInvalidEmailTest {

    @Mock
    private UserRegistrationService userRegistrationService;

    @InjectMocks
    private RegistrationController registrationController;

    @Test
    void userRegistration_givenInvalidEmail_shouldReturnError() {
        RegistrationRequest request = new RegistrationRequest("Ioannis", "Papadopoulos", "invalid-email", "ipapadopoulos1234", "+306912345678");
        ExtendedModelMap model = new ExtendedModelMap();
        String view = registrationController.handleFormSubmission(request, model);

        assertEquals("register", view);
        assertEquals("Invalid email address", model.get("errorMessage"));
        // Verification that no methods are called since the app should never get to this stage //
        verifyNoInteractions(userRegistrationService);
    }
}
