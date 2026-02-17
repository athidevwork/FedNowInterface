package com.example.fednow.controller;

import com.example.fednow.service.EmailService;
import com.example.fednow.service.HealthCheckService;
import com.example.fednow.service.KeyService;
import com.example.fednow.service.SignedMessagingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class FedNowController {

    private final SignedMessagingService messagingService;
    private final KeyService keyService;
    private final HealthCheckService healthCheckService;
    private final EmailService emailService;

    public FedNowController(SignedMessagingService messagingService, KeyService keyService, HealthCheckService healthCheckService, EmailService emailService) {
        this.messagingService = messagingService;
        this.keyService = keyService;
        this.healthCheckService = healthCheckService;
        this.emailService = emailService;
    }
    /**
     * Test sending an email to any address.
     * Example curl:
     * curl -X POST -d '{"to":"someone@example.com","subject":"Test","body":"Hello"}' -H "Content-Type: application/json" http://localhost:8080/api/test-email
     */
    @PostMapping("/test-email")
    public ResponseEntity<String> testEmail(@RequestBody EmailRequest req) {
        emailService.sendEmail(req.to, req.subject, req.body);
        return ResponseEntity.ok("Email sent to " + req.to);
    }

    public static class EmailRequest {
        public String to;
        public String subject;
        public String body;
    }



    /**
     * Publish a signed message with an arbitrary payload.
     *
     * Example curl:
     * <pre>
     * curl -X POST \
     *   -H "Content-Type: text/plain" \
     *   --data '<GetAllActiveFedNowKeys>test</GetAllActiveFedNowKeys>' \
     *   http://localhost:8080/api/publish-signed-message
     * </pre>
     */
    @PostMapping("/publish-signed-message")
    public ResponseEntity<String> publishSignedMessage(@RequestBody String payload) {
        messagingService.sendSignedMessage(payload);
        return ResponseEntity.ok("signed-message-published");
    }

    @PostMapping("/publish-get-all-keys")
    public ResponseEntity<String> publishGetAllKeys() {
        messagingService.publishGetAllActiveKeysRequest();
        return ResponseEntity.ok("published");
    }

    @PostMapping("/send-ping")
    public ResponseEntity<String> sendPing() {
        healthCheckService.sendPing();
        return ResponseEntity.ok("ping-sent");
    }

    @GetMapping("/keys/active")
    public ResponseEntity<?> getActiveKeys() {
        return ResponseEntity.ok(keyService.getActiveKeys());
    }
}
