package com.hua.greenride.core.broker;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.beans.factory.annotation.Qualifier;

import com.hua.greenride.core.port.model.SendSmsRequest;

public class SmsSender {
    @Autowired
    private RabbitTemplate template;
    @Autowired
    @Qualifier("smsQueue")
    private Queue queue;

    @Scheduled(fixedDelay = 1000, initialDelay = 500)
    public void send(SendSmsRequest request) {
        template.convertAndSend(queue.getName(), request);
    }
}
