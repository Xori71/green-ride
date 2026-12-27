package com.hua.greenride.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class SmsRestClientConfig {
    @Bean("smsRestClient")
    public RestClient smsRestClient() {
        RestClient.Builder builder = RestClient.builder();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        return builder.baseUrl("https://connect.routee.net/sms").requestFactory(factory).build();
    }
}
