package com.hua.greenride.core.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hua.greenride.config.RouteeProperties;
import com.hua.greenride.core.port.SmsPort;
import com.hua.greenride.core.port.model.SendSmsRequest;
import com.hua.greenride.core.port.model.SendSmsResult;
import com.hua.greenride.core.service.model.RouteeTokenResponse;

@Service
public class RouteeSmsService implements SmsPort {
    private static final Logger LOGGER = LoggerFactory.getLogger(RouteeSmsService.class);
    private static final String AUTHENTICATION_URL = "https://auth.routee.net/oauth/token";
    private static final String SMS_URL = "https://connect.routee.net/sms";
    
    // For quick mapping to JSON with Jackson (Why not use it since we have it ;P)
    private static record HttpRequestBody(
        @JsonProperty("body") String body,
        @JsonProperty("to") String to,
        @JsonProperty("from") String from
    ) {}

    private final RestClient restClient;
    private final RouteeProperties routeeProperties;


    public RouteeSmsService(
        final RestClient restClient,
        final RouteeProperties routeeProperties
    ) {
        if (restClient == null) throw new NullPointerException();
        if (routeeProperties == null) throw new NullPointerException();

        this.restClient = restClient;
        this.routeeProperties = routeeProperties;
    }

    private String fetchAccessToken() {
        LOGGER.info("Requesting access token");

        final String credentials = routeeProperties.getAppId() + ":" + routeeProperties.getAppSecret();
        final String encoded = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        RouteeTokenResponse response = restClient.post()
            .uri(AUTHENTICATION_URL)
            .header("authorization", "Basic " + encoded)
            .header("content-type", "application/x-www-form-urlencoded")
            .body("grant_type=client_credentials")
            .retrieve().body(RouteeTokenResponse.class);

        return response.accessToken();
    }

    @Cacheable("routeeAccessToken")
    private String getAccessToken() {
        return fetchAccessToken();
    }

    @CachePut("routeeAccessToken")
    private String refreshAccessToken() {
        return fetchAccessToken();
    }

    public SendSmsResult send(final SendSmsRequest smsRequest) {
        if (smsRequest == null) throw new NullPointerException();

        final String accessToken;
        try {
            accessToken = getAccessToken();
        } catch (HttpClientErrorException | HttpServerErrorException hee) {
            return new SendSmsResult(false, "Could not retreive access token. Reason: " + hee.getMessage());
        }

        String e164 = smsRequest.e164();
        String content = smsRequest.content();
        String sender = routeeProperties.getSender();
        if (e164 == null || content == null || sender == null) throw new NullPointerException();
        HttpRequestBody httpRequestBody = new HttpRequestBody(content, e164, sender);

        try {
            @SuppressWarnings("unused")
			String response = restClient.post()
                .uri(SMS_URL)
                .header("authorization", "Bearer " + accessToken)
                .header("content-type", "application/json")
                .body(httpRequestBody)
                .retrieve().body(String.class);
        } catch (HttpClientErrorException | HttpServerErrorException hee) {
            int httpStatusCode = hee.getStatusCode().value();
            if (httpStatusCode == 401 || httpStatusCode == 403) {
                // If failure due to token expiration, retry once
                return retrySend(httpRequestBody);    
            } else {
                String message = hee.getMessage();
                LOGGER.error(message);
                return new SendSmsResult(false, message);
            }
        }

        return new SendSmsResult(true, null);
    }

    private SendSmsResult retrySend(HttpRequestBody httpRequestBody) {
        final String newAccessToken;
        try {
            newAccessToken = refreshAccessToken();
        } catch (HttpClientErrorException | HttpServerErrorException hee) {
            return new SendSmsResult(false, "Could not retreive access token. Reason: " + hee.getMessage());
        }

        try {
            @SuppressWarnings("unused")
			String response = restClient.post()
                .uri(SMS_URL)
                .header("authorization", "Bearer " + newAccessToken)
                .header("content-type", "application/json")
                .body(httpRequestBody)
                .retrieve().body(String.class);
        } catch (HttpClientErrorException | HttpServerErrorException hee) {
            String message = hee.getMessage();
            LOGGER.error(message);
            return new SendSmsResult(false, message);
        }

        return new SendSmsResult(true, null);
    }
}
