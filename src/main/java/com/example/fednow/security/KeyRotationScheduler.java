package com.example.fednow.security;

import com.example.fednow.entity.FedNowKey;
import com.example.fednow.repository.FedNowKeyRepository;
import com.example.fednow.service.EmailService;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class KeyRotationScheduler {

    private final FedNowKeyRepository repository;
    private final SigningService signingService;
    private final Logger log = LoggerFactory.getLogger(KeyRotationScheduler.class);
    private final EmailService emailService;

    public KeyRotationScheduler(FedNowKeyRepository repository, SigningService signingService, EmailService emailService) {
        this.repository = repository;
        this.signingService = signingService;
        this.emailService = emailService;
    }

    // run daily to check for keys expiring within 30 days
    @Scheduled(cron = "0 0 1 * * *")
    public void rotateExpiringKeys() {
        log.info("Checking for expiring keys to rotate");
        LocalDate threshold = LocalDate.now().plusDays(30);
        List<FedNowKey> keys = repository.findAll();
        for (FedNowKey k : keys) {
            if (k.getExpiry() != null && k.getExpiry().isBefore(threshold)) {
                log.info("Key {} expiring on {} -- rotating", k.getKeyId(), k.getExpiry());
                emailService.sendKeyExpiryAlert(k.getKeyId(), k.getExpiry().toString());
                // generate replacement local key
                String newKeyId = signingService.createAndSaveKey(2048, true, 365);
                log.info("Created replacement key {}", newKeyId);
            }
        }
    }
}
