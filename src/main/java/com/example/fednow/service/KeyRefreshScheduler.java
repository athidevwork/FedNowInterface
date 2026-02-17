package com.example.fednow.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class KeyRefreshScheduler {

    private final KeyService keyService;
    private final Logger log = LoggerFactory.getLogger(KeyRefreshScheduler.class);

    public KeyRefreshScheduler(KeyService keyService) {
        this.keyService = keyService;
    }

    // Run every day at 18:30 (6:30pm)
    @Scheduled(cron = "0 30 18 * * *")
    public void dailyKeyRefresh() {
        log.info("Running daily key refresh");
        keyService.refreshKeysFromFedNow();
    }
}
