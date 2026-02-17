package com.example.fednow.listener;

import com.example.fednow.entity.HealthCheckStatus;
import com.example.fednow.repository.HealthCheckRepository;
import com.example.fednow.security.SigningService;
import com.example.fednow.service.MessageHandlerService;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class QueueListener {

    private final Logger log = LoggerFactory.getLogger(QueueListener.class);
    private final HealthCheckRepository repository;
    private final SigningService signingService;
    private final MessageHandlerService handlerService;

    public QueueListener(HealthCheckRepository repository, SigningService signingService, MessageHandlerService handlerService) {
        this.repository = repository;
        this.signingService = signingService;
        this.handlerService = handlerService;
    }

    @JmsListener(destination = "fednow.queue")
    @Transactional
    public void onMessage(String msg) {
        log.info("Received message from queue: {}", msg);
        if (msg == null) return;
        // expected format: payload::keyId::signature
        String[] parts = msg.split("::", 3);
        String payload = parts.length > 0 ? parts[0] : "";
        String keyId = parts.length > 1 ? parts[1] : null;
        String signature = parts.length > 2 ? parts[2] : null;

        boolean valid = false;
        if (keyId != null && signature != null && !keyId.isEmpty() && !signature.isEmpty()) {
            valid = signingService.verifyMessage(keyId, payload.getBytes(), signature);
        }

        // persist and route the message
        handlerService.handleIncoming(payload, keyId, valid);

        // also update health check if it's a ping response
        if (payload.contains("PONG") || payload.contains("ADMI.004-RESPONSE")) {
            HealthCheckStatus s = new HealthCheckStatus();
            s.setTimestamp(Instant.now());
            s.setStatus(valid ? "RECEIVED_PING_RESPONSE_VALID" : "RECEIVED_PING_RESPONSE_INVALID");
            repository.save(s);
        }
    }
}
