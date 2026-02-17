package com.example.fednow.service;

import com.example.fednow.entity.HealthCheckStatus;
import com.example.fednow.repository.HealthCheckRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class HealthCheckService {

    private final SignedMessagingService messagingService;
    private final HealthCheckRepository repository;
    private final Logger log = LoggerFactory.getLogger(HealthCheckService.class);

    public HealthCheckService(SignedMessagingService messagingService, HealthCheckRepository repository) {
        this.messagingService = messagingService;
        this.repository = repository;
    }

    @Scheduled(fixedRate = 60_000)
    public void scheduledHealthCheck() {
        log.info("Running scheduled health check");
        sendPing();
    }

    public void sendPing() {
        // publish a ping message and record a placeholder status
        messagingService.publishPing();
        HealthCheckStatus s = new HealthCheckStatus();
        s.setTimestamp(Instant.now());
        s.setStatus("SENT_PING");
        repository.save(s);
    }
}
