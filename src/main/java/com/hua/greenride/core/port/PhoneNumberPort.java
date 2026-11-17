package com.hua.greenride.core.port;

import com.hua.greenride.core.port.model.PhoneNumberValidationResult;

public interface PhoneNumberPort {
    public PhoneNumberValidationResult validate(final String phoneNumber);
}
