package com.example.fednow.service;

import org.springframework.stereotype.Service;

@Service
public class MessagingService {

    private final SignedMessagingService signedMessagingService;

    public MessagingService(SignedMessagingService signedMessagingService) {
        this.signedMessagingService = signedMessagingService;
    }

    public void publishGetAllActiveKeysRequest() {
        signedMessagingService.publishGetAllActiveKeysRequest();
    }

    public void publishPing() {
        signedMessagingService.publishPing();
    }

    public void sendSignedMessage(String payload) {
        signedMessagingService.sendSignedMessage(payload);
    }
}
