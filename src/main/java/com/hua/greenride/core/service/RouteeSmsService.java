package com.hua.greenride.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hua.greenride.config.RouteeProperties;
import com.hua.greenride.core.port.SmsPort;
import com.hua.greenride.core.port.model.SendSmsRequest;
import com.hua.greenride.core.port.model.SendSmsResult;

@Service
public class RouteeSmsService implements SmsPort {
    private static final Logger LOGGER = LoggerFactory.getLogger(RouteeSmsService.class);
    private static final String SMS_URL = "https://connect.routee.net/sms";
    private static final int SMS_SEND_RETRIES = 1;
    
    // For quick mapping to JSON with Jackson (Why not use it since we have it ;P)
    private static record HttpRequestBody(
        @JsonProperty("body") String body,
        @JsonProperty("to") String to,
        @JsonProperty("from") String from
    ) {}

    private final RestClient restClient;
    private final RouteeProperties routeeProperties;
    private final RouteeTokenService routeeTokenService;


    public RouteeSmsService(
        final RestClient restClient,
        final RouteeProperties routeeProperties,
        final RouteeTokenService routeeTokenService
    ) {
        if (restClient == null) throw new NullPointerException();
        if (routeeProperties == null) throw new NullPointerException();
        if (routeeTokenService == null) throw new NullPointerException();

        this.restClient = restClient;
        this.routeeProperties = routeeProperties;
        this.routeeTokenService = routeeTokenService;
    }

    public SendSmsResult send(final SendSmsRequest smsRequest) {
        if (smsRequest == null) throw new NullPointerException();

        String e164 = smsRequest.e164();
        String content = smsRequest.content();
        String sender = routeeProperties.getSender();
        if (e164 == null || content == null || sender == null) throw new NullPointerException();
        HttpRequestBody httpRequestBody = new HttpRequestBody(content, e164, sender);

        String accessToken;
        for (int retries = 0; retries <= SMS_SEND_RETRIES; retries++) {
            try {
                if (retries == 0) {
                    accessToken = routeeTokenService.getAccessToken();
                } else {
                    accessToken = routeeTokenService.getNewAccessToken();
                }
            } catch (HttpClientErrorException | HttpServerErrorException hee) {
                return new SendSmsResult(false, "Could not retreive access token. Reason: " + hee.getMessage());
            }

            try {
                restClient.post()
                    .uri(SMS_URL)
                    .header("authorization", "Bearer " + accessToken)
                    .header("content-type", "application/json")
                    .body(httpRequestBody)
                    .retrieve().body(String.class);
            } catch (HttpClientErrorException | HttpServerErrorException hee) {
                int httpStatusCode = hee.getStatusCode().value();
                if ((httpStatusCode == 401 || httpStatusCode == 403) && retries < SMS_SEND_RETRIES) {
                    LOGGER.info("Routee token has expired. Fetching new one...");
                    continue;
                } else {
                    String message = hee.getMessage();
                    LOGGER.error(message);
                    return new SendSmsResult(false, message);
                }
            }
        }

        return new SendSmsResult(true, null);
    }
}
