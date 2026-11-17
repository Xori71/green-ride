package com.hua.greenride.core.service.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RouteeTokenResponse(@JsonProperty("access_token") String accessToken) {}
