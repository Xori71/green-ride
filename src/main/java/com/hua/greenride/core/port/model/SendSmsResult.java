package com.hua.greenride.core.port.model;

public record SendSmsResult(
    boolean sent,
    String error
) {}
