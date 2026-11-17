package com.hua.greenride.core.port.model;

public record RegistrationResult(boolean created, String failureReason, UserView personView) {
    public static RegistrationResult success(final UserView userView) {
        if (userView == null)
            throw new NullPointerException();
        return new RegistrationResult(true, null, userView);
    }

    public static RegistrationResult fail(final String failureReason) {
        if (failureReason == null)
            throw new NullPointerException();
        if (failureReason.isBlank())
            throw new IllegalArgumentException();
        return new RegistrationResult(false, failureReason, null);
    }
}
