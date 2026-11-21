package com.hua.greenride;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import com.hua.greenride.config.Argon2Properties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableCaching
@EnableConfigurationProperties(Argon2Properties.class)
public class GreenrideApplication {
    public static void main(String[] args) {
        SpringApplication.run(GreenrideApplication.class, args);
    }
}
