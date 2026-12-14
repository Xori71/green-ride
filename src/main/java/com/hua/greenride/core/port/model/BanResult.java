package com.hua.greenride.core.port.model;

public record BanResult(boolean done, String failureReason) {
    public static BanResult success() {
        return new BanResult(true, null);
    }

    public static BanResult fail(final String failureReason) {
        if (failureReason == null) throw new NullPointerException();
        if (failureReason.isBlank()) throw new IllegalArgumentException();
        return new BanResult(false, failureReason);
    }
}