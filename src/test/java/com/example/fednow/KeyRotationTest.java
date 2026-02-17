package com.example.fednow;

import com.example.fednow.repository.FedNowKeyRepository;
import com.example.fednow.security.KeyRotationScheduler;
import com.example.fednow.security.SigningService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class KeyRotationTest {

    @Autowired
    private SigningService signingService;

    @Autowired
    private FedNowKeyRepository keyRepository;

    @Autowired
    private KeyRotationScheduler rotationScheduler;

    @Test
    void rotationCreatesReplacementForExpiringKeys() {
        long before = keyRepository.count();
        signingService.createAndSaveKey(2048, true, 10); // expires in 10 days
        rotationScheduler.rotateExpiringKeys();
        long after = keyRepository.count();
        Assertions.assertTrue(after > before, "Rotation should create at least one new key");
    }
}
