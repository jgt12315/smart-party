package com.smartparty;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartPartyApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartPartyApplication.class, args);
    }
}
