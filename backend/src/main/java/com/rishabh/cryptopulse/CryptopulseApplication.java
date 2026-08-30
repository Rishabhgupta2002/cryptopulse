package com.rishabh.cryptopulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class CryptopulseApplication {
    public static void main(String[] args) {
        SpringApplication.run(CryptopulseApplication.class, args);
    }
}
