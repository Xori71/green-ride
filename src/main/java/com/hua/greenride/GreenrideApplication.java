package com.hua.greenride;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class GreenrideApplication {
    public static void main(String[] args) {
        SpringApplication.run(GreenrideApplication.class, args);
    }
}
