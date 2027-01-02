package com.hua.greenride.core.service;

import com.hua.greenride.core.broker.SmsSender;
import com.hua.greenride.core.port.model.RegistrationRequest;
import com.hua.greenride.core.port.model.RegistrationResult;
import com.hua.greenride.core.port.model.SendSmsRequest;
import com.hua.greenride.core.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.net.ConnectException;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class RegistrationSMSFailureTest {

    @MockitoBean
    private SmsSender smsSender;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRegistrationService userRegistrationService;

    @Test
    void userRegistration_givenRabbitMQDown_shouldStillCreateUser(){
        RegistrationRequest request = new RegistrationRequest("Ioannis", "Papadopoulos", "ipapadopoulos@gmail.com", "ipapadopoulos1234!", "+306912345678");

        doThrow(new AmqpConnectException(new ConnectException("Connection Refused"))).when(smsSender).send(any(SendSmsRequest.class));

        RegistrationResult result = userRegistrationService.register(request);

        assertTrue(result.created());
        assertTrue(userRepository.existsByEmailIgnoreCase("ipapadopoulos@gmail.com"));
        verify(smsSender).send(any(SendSmsRequest.class));
    }
}
