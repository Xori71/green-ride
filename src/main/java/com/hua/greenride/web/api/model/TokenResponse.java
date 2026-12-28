package com.hua.greenride.web.api.model;

public record TokenResponse(String token, String tokenType, long expiresSeconds) {
}
