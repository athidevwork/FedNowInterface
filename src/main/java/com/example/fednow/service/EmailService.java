package com.example.fednow.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final Logger log = LoggerFactory.getLogger(EmailService.class);
    private final JavaMailSender mailSender;

    @Value("${fednow.alert.email:athiyamanm@gmail.com}")
    private String alertEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendKeyExpiryAlert(String keyId, String expiresOn) {
        String subject = "FedNow Key Expiry Alert: " + keyId;
        String body = "Key with ID '" + keyId + "' is expiring on " + expiresOn + ". Please renew and update with FedNow.";
        sendEmail(alertEmail, subject, body);
        log.warn("Key expiry alert sent for keyId={} expiresOn={}", keyId, expiresOn);
    }

    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}: {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage(), e);
        }
    }
}
