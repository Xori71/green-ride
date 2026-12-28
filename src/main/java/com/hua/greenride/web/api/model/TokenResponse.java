package com.hua.greenride.web.api.model;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
