package com.hua.greenride.core.service;

import org.springframework.stereotype.Component;

import com.hua.greenride.config.Argon2Properties;
import com.hua.greenride.core.service.model.PasswordDetails;
import com.password4j.Argon2Function;
import com.password4j.Hash;
import com.password4j.Password;

@Component
public class PasswordHasher {
    private final Argon2Function argon2;

    public PasswordHasher(Argon2Properties properties) {
        if (properties == null) throw new NullPointerException();

        this.argon2 = Argon2Function.getInstance(
            properties.getMemory(),
            properties.getIterations(),
            properties.getParallelism(),
            properties.getLength(),
            properties.getType()
        );
    }

    public PasswordDetails hash(String rawPassword) {
        Hash hashedPassword = Password.hash(rawPassword).addRandomSalt().with(argon2);
        return new PasswordDetails(hashedPassword.getResult(), hashedPassword.getSalt());
    }

    public PasswordDetails hash(String rawPassword, String salt) {
        Hash hashedPassword = Password.hash(rawPassword).addSalt(salt).with(argon2);
        return new PasswordDetails(hashedPassword.getResult(), hashedPassword.getSalt());
    }
}
