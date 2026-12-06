package com.hua.greenride.core.broker;

import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

import com.hua.greenride.core.port.model.SendSmsRequest;
import com.hua.greenride.core.port.model.SendSmsResult;
import com.hua.greenride.core.service.RouteeSmsService;

@RabbitListener(queues = "sms-queue", concurrency = "${rabbitmq.sms.receiver.concurrency}")
public class SmsReceiver {
    private final RouteeSmsService smsService;

    public SmsReceiver(RouteeSmsService smsService) {
        if (smsService == null) throw new NullPointerException();

        this.smsService = smsService;
    }

    @RabbitHandler
    public void receive(SendSmsRequest request) {
        SendSmsResult result = smsService.send(request);
        if (!result.sent()) throw new AmqpRejectAndDontRequeueException(result.error());
    }
}
