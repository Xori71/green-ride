package com.hua.greenride.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.hua.greenride.core.broker.SmsSender;
import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.model.UserStatus;
import com.hua.greenride.core.port.RegistrationPort;
import com.hua.greenride.core.port.model.PhoneNumberValidationResult;
import com.hua.greenride.core.port.model.RegistrationRequest;
import com.hua.greenride.core.port.model.RegistrationResult;
import com.hua.greenride.core.port.model.SendSmsRequest;
import com.hua.greenride.core.port.model.UserView;
import com.hua.greenride.core.repository.UserRepository;
import com.hua.greenride.core.service.model.PasswordDetails;
import com.password4j.BadParametersException;

@Service
public class UserRegistrationService implements RegistrationPort {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserRegistrationService.class);

    private final SmsSender smsSender;
    private final PhoneNumberValidator phoneNumberValidator;
    private final UserMapper userMapper;
    private final PasswordHasher passwordHasher;
    private final UserRepository userRepository;

    public UserRegistrationService(
        final PhoneNumberValidator phoneNumberValidator,
        final UserMapper userMapper,
        final UserRepository userRepository,
        final SmsSender smsSender,
        final PasswordHasher passwordHasher
    ) {
        if (userMapper == null) throw new NullPointerException();
        if (userRepository == null) throw new NullPointerException();
        if (phoneNumberValidator == null) throw new NullPointerException();
        if (smsSender == null) throw new NullPointerException();
        if (passwordHasher == null) throw new NullPointerException();

        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.phoneNumberValidator = phoneNumberValidator;
        this.smsSender = smsSender;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public RegistrationResult register(final RegistrationRequest request) {
        if (request == null) throw new NullPointerException();

        final String firstName = request.firstName().stripLeading().stripTrailing();
        final String lastName = request.lastName().stripLeading().stripTrailing();
        final String email = request.email().strip();
        final String rawPassword = request.rawPassword();
        final String phoneNumber = request.phoneNumber().strip();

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
        final String passwordSalt;
        try {
            PasswordDetails details = passwordHasher.hash(rawPassword);
            hashedPassword = details.hashedPassword();
            passwordSalt = details.salt();
        } catch (BadParametersException bpe) {
            LOGGER.error("Bad arguments passed to hasher config");
            return RegistrationResult.fail("Internal error");
        }

        User user = new User(
            null,
            firstName,
            lastName,
            email,
            hashedPassword,
            passwordSalt,
            formattedPhoneNumber,
            UserRole.PASSENGER,
            UserStatus.ACTIVE,
            null
        );
        userRepository.save(user);

        SendSmsRequest smsRequest = new SendSmsRequest(formattedPhoneNumber, "You have been succesfully registered to GreenRide!", "register:" + email.toLowerCase());
        smsSender.send(smsRequest);

        final UserView userView;
        try {
            userView = userMapper.userToUserView(user);
        } catch (IllegalArgumentException iae) {
            return RegistrationResult.fail("Internal server error");
        }

        return RegistrationResult.success(userView);
    }
}
