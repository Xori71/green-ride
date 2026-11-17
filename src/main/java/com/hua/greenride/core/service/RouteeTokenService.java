package com.hua.greenride.core.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.hua.greenride.config.RouteeProperties;
import com.hua.greenride.core.service.model.RouteeTokenResponse;

@Service
public class RouteeTokenService {
    private static final String AUTHENTICATION_URL = "https://auth.routee.net/oauth/token";

    RouteeProperties routeeProperties;
    RestClient restClient;

    public RouteeTokenService(
        RouteeProperties routeeProperties,
        RestClient restClient
    ) {
        if (routeeProperties == null) throw new NullPointerException();
        if (restClient == null) throw new NullPointerException();

        this.routeeProperties = routeeProperties;
        this.restClient = restClient;
    }

    private String fetchToken() {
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

    @Cacheable("routee_access_token")
    public String getAccessToken() {
        return fetchToken();
    }

    @CachePut("routee_access_token")
    public String getNewAccessToken() {
        return fetchToken();
    }
}
