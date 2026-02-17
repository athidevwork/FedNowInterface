package com.example.fednow.integration;

import com.example.fednow.entity.MessageRecord;
import com.example.fednow.repository.MessageRecordRepository;
import com.example.fednow.security.SigningService;
import com.example.fednow.service.SignedMessagingService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class MQIntegrationTest {

    @Autowired
    private SignedMessagingService messagingService;

    @Autowired
    private SigningService signingService;

    @Autowired
    private MessageRecordRepository recordRepository;

    @Test
    void signedMessageIsPublishedAndConsumed() throws Exception {
        // create a local key
        String keyId = signingService.createAndSaveKey(2048, true, 90);

        // publish a GetAllActiveFedNowKeys request
        messagingService.publishGetAllActiveKeysRequest();

        // wait for listener to process
        Instant deadline = Instant.now().plus(Duration.ofSeconds(8));
        while (Instant.now().isBefore(deadline) && recordRepository.count() == 0) {
            Thread.sleep(200);
        }

        List<MessageRecord> all = recordRepository.findAll();
        Assertions.assertFalse(all.isEmpty(), "Expected at least one message record");
        boolean found = all.stream().anyMatch(r -> "GetAllActiveFedNowKeys".equals(r.getMessageType()) && r.isValidSignature());
        Assertions.assertTrue(found, "Should find signed GetAllActiveFedNowKeys message");
    }
}
