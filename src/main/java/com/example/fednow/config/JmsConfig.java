package com.example.fednow.config;

import javax.jms.Queue;
import org.apache.activemq.command.ActiveMQQueue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JmsConfig {


    @Bean
    public Queue fednowQueue() {
        return new ActiveMQQueue("fednow.queue");
    }
}
