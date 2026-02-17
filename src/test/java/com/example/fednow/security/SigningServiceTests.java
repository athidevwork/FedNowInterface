package com.example.fednow.security;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class SigningServiceTests {

    @Autowired
    private SigningService signingService;

    @Test
    void signAndVerifyRoundtrip() {
        String keyId = signingService.createAndSaveKey(2048, true, 90);
        String message = "hello fednow";
        var sigOpt = signingService.signMessage(keyId, message.getBytes());
        Assertions.assertTrue(sigOpt.isPresent(), "Signature should be present");
        String sig = sigOpt.get();
        boolean ok = signingService.verifyMessage(keyId, message.getBytes(), sig);
        Assertions.assertTrue(ok, "Signature should verify");
    }
}
