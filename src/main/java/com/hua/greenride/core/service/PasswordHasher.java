package com.hua.greenride.core.service;

import org.springframework.stereotype.Component;

import com.password4j.Hash;
import com.password4j.Password;

@Component
public class PasswordHasher {
    public String hash(String rawPassword) {
        Hash hashedPassword = Password.hash(rawPassword).addRandomSalt().withArgon2();
        return hashedPassword.getResult();
    }

    public String hash(String rawPassword, String salt) {
        Hash hashedPassword = Password.hash(rawPassword).addSalt(salt).withArgon2();
        return hashedPassword.getResult();
    }

    public boolean check(String rawPassword, String hashedPassword) {
        return Password.check(rawPassword, hashedPassword).withArgon2();
    }
}
