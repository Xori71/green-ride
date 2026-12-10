package com.hua.greenride.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.hua.greenride.core.broker.SmsReceiver;
import com.hua.greenride.core.broker.SmsSender;
import com.hua.greenride.core.service.RouteeSmsService;

@Configuration
public class RabbitMqConfig {
    @Bean
    public Queue smsQueue() {
        return QueueBuilder.durable("sms-queue")
            .quorum()
            .deadLetterExchange("")
            .deadLetterRoutingKey("sms-dlqueue")
            .build();
    }

    @Bean
    public Queue SmsDeadLetterQueue() {
        return QueueBuilder.durable("sms-dlqueue").quorum().build();
    }

    @Bean
    public SmsReceiver receiver(RouteeSmsService smsService) {
        return new SmsReceiver(smsService);
    }

    @Bean 
    public SmsSender sender() {
        return new SmsSender();
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter("com.hua.greenride.core.port.model");
    }
}
