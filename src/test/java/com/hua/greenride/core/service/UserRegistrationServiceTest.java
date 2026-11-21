package com.hua.greenride.core.service;
import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.port.model.*;
import com.hua.greenride.core.repository.UserRepository;
import com.hua.greenride.core.service.model.PassengerView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.nio.charset.StandardCharsets;


@ExtendWith(MockitoExtension.class)
public class UserRegistrationServiceTest {

    @Mock
    private PhoneNumberValidator phoneNumberValidator;

    @Mock
    private RouteeSmsService smsService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserRegistrationService userRegistrationService;

    @Test
    void userRegistration_givenValidDetails_shouldCreatePassenger() throws NoSuchAlgorithmException{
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

        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update("ipapadopoulos1234".getBytes(StandardCharsets.UTF_8));
        byte[] passwordDigest = md.digest();
        String expectedPasswordHash = HexFormat.of().formatHex(passwordDigest);
        assertEquals(expectedPasswordHash, mockUser.getPasswordHashed());

        assertEquals("+306912345678", mockUser.getPhoneNumber());
        assertEquals(UserRole.PASSENGER, mockUser.getRole());

        verify(phoneNumberValidator).validate(request.phoneNumber());
        verify(smsService).send(any(SendSmsRequest.class));

    }
}
