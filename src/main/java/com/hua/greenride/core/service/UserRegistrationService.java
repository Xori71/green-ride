package com.hua.greenride.core.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.model.UserStatus;
import com.hua.greenride.core.port.model.PhoneNumberValidationResult;
import com.hua.greenride.core.port.model.RegistrationRequest;
import com.hua.greenride.core.port.model.RegistrationResult;
import com.hua.greenride.core.port.model.SendSmsRequest;
import com.hua.greenride.core.port.model.SendSmsResult;
import com.hua.greenride.core.port.model.UserView;
import com.hua.greenride.core.repository.UserRepository;
import com.hua.greenride.core.port.RegistrationPort;

@Service
public class UserRegistrationService implements RegistrationPort {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserRegistrationService.class);

    private final RouteeSmsService smsService;
    private final PhoneNumberValidator phoneNumberValidator;
    private final UserMapper userMapper;
    private final UserRepository userRepository;

    public UserRegistrationService(
        final PhoneNumberValidator phoneNumberValidator,
        final UserMapper userMapper,
        final UserRepository userRepository,
        final RouteeSmsService smsService
    ) {
        if (userMapper == null) throw new NullPointerException();
        if (userRepository == null) throw new NullPointerException();
        if (phoneNumberValidator == null) throw new NullPointerException();
        if (smsService == null) throw new NullPointerException();
        
        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.phoneNumberValidator = phoneNumberValidator;
        this.smsService = smsService;
    }

    @Override
    public RegistrationResult register(final RegistrationRequest request) {
        if (request == null) throw new NullPointerException();

        final String firstName = request.firstName().stripLeading().stripTrailing();
        final String lastName = request.lastName().stripLeading().stripTrailing();
        final String email = request.email().strip();
        final String rawPassword = request.rawPassword();
        final String phoneNumber = request.phoneNumber().strip();

        // Email validation
        Pattern p = Pattern.compile("^[a-zA-Z0–9._%+-]+@[a-zA-Z0–9.-]+\\.[a-zA-Z]{2,}$");
        Matcher m = p.matcher(email);
        if (!m.matches()) {
            return RegistrationResult.fail("Invalid email address");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            return RegistrationResult.fail("A user with this email has already been registered"); 
        }

        PhoneNumberValidationResult result = phoneNumberValidator.validate(phoneNumber);
        String formattedPhoneNumber;
        if (result.isValidMobile()) {
            formattedPhoneNumber = result.e164();
        } else {
            return RegistrationResult.fail(result.error());
        }

        if (userRepository.existsByPhoneNumber(formattedPhoneNumber)) {
            return RegistrationResult.fail("A user with this phone number has already been registered");
        }

        final String hashedPassword;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(rawPassword.getBytes(StandardCharsets.UTF_8));
            byte[] passwordDigest = md.digest();
            String hexPasswordDigest = HexFormat.of().formatHex(passwordDigest);
            hashedPassword = hexPasswordDigest;
        } catch (NoSuchAlgorithmException nsae) {
            LOGGER.error("Encryption algorithm could not be resolved");
            return RegistrationResult.fail("Internal error");
        }

        User user = new User();
        user.setId(null);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPasswordHashed(hashedPassword);
        user.setRole(UserRole.PASSENGER);
        user.setPhoneNumber(formattedPhoneNumber);
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(null);
        userRepository.save(user);

        SendSmsRequest smsRequest = new SendSmsRequest(formattedPhoneNumber, "You have been succesfully registered to GreenRide!");
        SendSmsResult smsResult = smsService.send(smsRequest);
        if (!smsResult.sent()) {
            LOGGER.error("Registration SMS was not sent. Reason: " + result.error());
        }

        final UserView userView = userMapper.userToUserView(user);
        return RegistrationResult.success(userView);
    }
}
