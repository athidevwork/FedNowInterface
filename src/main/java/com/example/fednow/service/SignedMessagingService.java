package com.example.fednow.service;

import com.example.fednow.entity.FedNowKey;
import com.example.fednow.security.SigningService;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Optional;
import javax.jms.Queue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
public class SignedMessagingService {

    private final JmsTemplate jmsTemplate;
    private final Queue fednowQueue;
    private final SigningService signingService;
    private final KeyService keyService;
    private final Logger log = LoggerFactory.getLogger(SignedMessagingService.class);

    public SignedMessagingService(JmsTemplate jmsTemplate, Queue fednowQueue, SigningService signingService, KeyService keyService) {
        this.jmsTemplate = jmsTemplate;
        this.fednowQueue = fednowQueue;
        this.signingService = signingService;
        this.keyService = keyService;
    }

    public void publishGetAllActiveKeysRequest() {
        sendSignedMessage("GetAllActiveFedNowKeys");
    }

    public void publishPing() {
        sendSignedMessage("ADMI.004-PING");
    }

    public void sendSignedMessage(String payload) {
        try {
                // prefer local keys that have private key material available
                Optional<FedNowKey> keyOpt = keyService.getActiveKeys().stream()
                    .filter(k -> Boolean.TRUE.equals(k.getLocal()))
                    .filter(k -> k.getExpiry() == null || k.getExpiry().isAfter(LocalDate.now()))
                    .filter(k -> k.getKeyMaterial() != null && k.getKeyMaterial().contains("::") && k.getKeyMaterial().split("::").length >= 2 && !k.getKeyMaterial().split("::")[1].isBlank())
                    .min(Comparator.comparing(FedNowKey::getExpiry, Comparator.nullsLast(Comparator.naturalOrder())));

                // fallback to any local key if none with private material
                if (keyOpt.isEmpty()) {
                keyOpt = keyService.getActiveKeys().stream()
                    .filter(k -> Boolean.TRUE.equals(k.getLocal()))
                    .filter(k -> k.getExpiry() == null || k.getExpiry().isAfter(LocalDate.now()))
                    .min(Comparator.comparing(FedNowKey::getExpiry, Comparator.nullsLast(Comparator.naturalOrder())));
                }

            if (keyOpt.isEmpty()) {
                log.warn("No active local key available - sending unsigned message");
                jmsTemplate.convertAndSend(fednowQueue, payload + "::" + "" + "::" + "");
                return;
            }

            FedNowKey key = keyOpt.get();
            Optional<String> sig = signingService.signMessage(key.getKeyId(), payload.getBytes());
            String signature = sig.orElse("");
            String composite = payload + "::" + key.getKeyId() + "::" + signature;
            jmsTemplate.convertAndSend(fednowQueue, composite);
        } catch (Exception e) {
            log.error("Failed to send signed message", e);
        }
    }
}
