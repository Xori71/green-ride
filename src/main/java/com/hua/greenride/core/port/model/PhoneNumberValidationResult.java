package com.hua.greenride.core.port.model;

public record PhoneNumberValidationResult(
    String rawPhoneNumber,
    boolean valid,
    String type,
    String e164,
    String error
) {
    public boolean isValidMobile() {
        if (!this.valid || this.type == null) return false;
        return (this.type.equals("MOBILE"));
    }
}
