package com.hua.greenride.core.service;
import com.hua.greenride.config.Argon2Properties;
import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.port.model.*;
import com.hua.greenride.core.repository.UserRepository;
import com.hua.greenride.core.service.model.PassengerView;
import com.password4j.Argon2Function;
import com.password4j.Password;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@SpringBootTest
@ActiveProfiles("test")
public class UserRegistrationServiceTest {

    @MockitoBean
    private PhoneNumberValidator phoneNumberValidator;

    @MockitoBean
    private RouteeSmsService smsService;

    @MockitoBean
    private UserMapper userMapper;

    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private UserRegistrationService userRegistrationService;

    @Autowired
    private Argon2Properties argon2Properties;

    @Test
    void userRegistration_givenValidDetails_shouldCreatePassenger(){
        RegistrationRequest request = new RegistrationRequest(
                "Ioannis","Papadopoulos", "ipapadopoulos@gmail.com", "ipapadopoulos1234", "+306912345678"
        );

        when(userRepository.existsByEmailIgnoreCase("ipapadopoulos@gmail.com")).thenReturn(false);

        when(phoneNumberValidator.validate("+306912345678")).thenReturn(new PhoneNumberValidationResult("+306912345678", true, "MOBILE", "+306912345678", null));

        when(userRepository.existsByPhoneNumber("+306912345678")).thenReturn(false);

        when(smsService.send(any(SendSmsRequest.class))).thenReturn(new SendSmsResult(true, null));

        PassengerView passengerView = new PassengerView(
                1L, "ipapadopoulos@gmail.com", "Ioannis", "Papadopoulos", "+306912345678", UserRole.PASSENGER, null
        );
        when(userMapper.userToUserView(any(User.class))).thenReturn(passengerView);

        RegistrationResult result = userRegistrationService.register(request);

        assertTrue(result.created());
        assertEquals(passengerView, result.personView());

        ArgumentCaptor<User> userArgumentCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userArgumentCaptor.capture());

        User mockUser = userArgumentCaptor.getValue();

        assertEquals("Ioannis", mockUser.getFirstName());
        assertEquals("Papadopoulos", mockUser.getLastName());
        assertEquals("ipapadopoulos@gmail.com", mockUser.getEmail());

        String storedPasswordHash = mockUser.getPasswordHashed();
        assertNotNull(storedPasswordHash);
        assertNotEquals(request.rawPassword(), storedPasswordHash);

        Argon2Function argon2Function = Argon2Function.getInstance(
                argon2Properties.getMemory(),
                argon2Properties.getIterations(),
                argon2Properties.getParallelism(),
                argon2Properties.getLength(),
                argon2Properties.getType()
        );
        assertTrue(Password.check(request.rawPassword(), storedPasswordHash).with(argon2Function));
        assertFalse(Password.check("incorrect-password", storedPasswordHash).with(argon2Function));

        assertEquals("+306912345678", mockUser.getPhoneNumber());
        assertEquals(UserRole.PASSENGER, mockUser.getRole());

        verify(phoneNumberValidator).validate(request.phoneNumber());
        verify(smsService).send(any(SendSmsRequest.class));

    }
}
