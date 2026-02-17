package com.example.fednow.config;

import com.example.fednow.resource.FedNowJerseyResource;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        register(FedNowJerseyResource.class);
    }
}
