package com.example.fednow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableJms
public class FedNowApplication {
    public static void main(String[] args) {
        SpringApplication.run(FedNowApplication.class, args);
    }
}
