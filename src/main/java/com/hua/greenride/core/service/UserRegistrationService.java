package com.hua.greenride.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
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
import com.password4j.BadParametersException;

@Service
public class UserRegistrationService implements RegistrationPort {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserRegistrationService.class);

    private static final int PASSWORD_MIN_LENGTH = 8;
    private static final int PASSWORD_MAX_LENGTH = 128;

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

        // Cheap checks go first, so we don't query the database for an input we would reject anyway
        if (!isStrongPassword(rawPassword)) {
            return RegistrationResult.fail("Password must be 8 to 128 characters with a letter, a number and a special character");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            return RegistrationResult.fail("A user with this email has already been registered");
        }

        PhoneNumberValidationResult result = phoneNumberValidator.validate(phoneNumber);
        String formattedPhoneNumber;
        if (result.isValidMobile()) {
            formattedPhoneNumber = result.e164();
        } else {
            if(result.error() == null){
                return RegistrationResult.fail("Please enter a mobile phone number"); // If statement in case someone tries to create an account with a landline phone number //
            }
            return RegistrationResult.fail(result.error());
        }

        if (userRepository.existsByPhoneNumber(formattedPhoneNumber)) {
            return RegistrationResult.fail("A user with this phone number has already been registered");
        }

        final String hashedPassword;
        try {
            hashedPassword = passwordHasher.hash(rawPassword);
        } catch (BadParametersException bpe) {
            LOGGER.error("Bad arguments passed to hasher config");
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

        SendSmsRequest smsRequest = new SendSmsRequest(formattedPhoneNumber, "You have been succesfully registered to GreenRide!", "register:" + email.toLowerCase());
        try {
            smsSender.send(smsRequest);
        }catch(AmqpException e){
            LOGGER.error("Could not queue sms: {}", e.getMessage());
        }
        final UserView userView = userMapper.userToUserView(user);
        return RegistrationResult.success(userView);
    }

    private static boolean isStrongPassword(final String password) {
        // Length, then at least one letter, one digit and one special character
        return password != null
            && password.length() >= PASSWORD_MIN_LENGTH
            && password.length() <= PASSWORD_MAX_LENGTH
            && password.matches(".*\\p{L}.*")
            && password.matches(".*\\d.*")
            && password.matches(".*[^\\p{L}\\d].*");
    }
}
