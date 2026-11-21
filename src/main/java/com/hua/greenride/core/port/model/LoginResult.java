package com.hua.greenride.core.port.model;

public record LoginResult(
    boolean loggedin,
    String failureReason,
    UserView userView
) {
    public static LoginResult success(UserView userView) {
        if (userView == null) throw new NullPointerException();
        return new LoginResult(true, null, userView);
    }

    public static LoginResult fail(String message) {
        if (message == null) throw new NullPointerException();
        if (message.isBlank()) throw new IllegalArgumentException();
        return new LoginResult(false, message, null);
    }
}
