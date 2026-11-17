package com.hua.greenride.core.service;

import org.springframework.stereotype.Component;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberFormat;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;
import com.hua.greenride.core.port.PhoneNumberPort;
import com.hua.greenride.core.port.model.PhoneNumberValidationResult;

@Component
public class PhoneNumberValidator implements PhoneNumberPort {
    PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();

    public PhoneNumberValidationResult validate(final String phoneNumber) {
        try {
            PhoneNumber phoneNumberProto = phoneNumberUtil.parse(phoneNumber, "GR");
            if (!phoneNumberUtil.isValidNumber(phoneNumberProto)) {
                return new PhoneNumberValidationResult(phoneNumber, false, null, null, "Phone number is invalid");
            }
            String e164 = phoneNumberUtil.format(phoneNumberProto, PhoneNumberFormat.E164);
            String type = phoneNumberUtil.getNumberType(phoneNumberProto).toString();
            return new PhoneNumberValidationResult(phoneNumber, true, type, e164, null);
        } catch (NumberParseException nfe) {
            return new PhoneNumberValidationResult(phoneNumber, false, null, null, "Internal server error");
        }
    }

}
