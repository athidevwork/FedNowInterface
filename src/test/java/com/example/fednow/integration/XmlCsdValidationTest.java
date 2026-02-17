package com.example.fednow.integration;

import com.example.fednow.entity.MessageRecord;
import com.example.fednow.repository.MessageRecordRepository;
import com.example.fednow.service.MessageHandlerService;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class XmlCsdValidationTest {

    @Autowired
    private MessageHandlerService handlerService;

    @Autowired
    private MessageRecordRepository recordRepository;

    @Test
    void invalidXmlSchemaIsFlagged() {
        String invalidXml = "<UnknownElement>bad</UnknownElement>";
        handlerService.handleIncoming(invalidXml, "test-key", true);
        List<MessageRecord> all = recordRepository.findAll();
        boolean found = all.stream().anyMatch(r -> "invalid-xml-schema".equals(r.getMessageType()));
        Assertions.assertTrue(found, "Should flag invalid XML schema");
    }

    @Test
    void validXmlSchemaIsAccepted() {
        String validXml = "<GetAllActiveFedNowKeys>test</GetAllActiveFedNowKeys>";
        handlerService.handleIncoming(validXml, "test-key", true);
        List<MessageRecord> all = recordRepository.findAll();
        boolean found = all.stream().anyMatch(r -> "GetAllActiveFedNowKeys".equals(r.getMessageType()));
        Assertions.assertTrue(found, "Should accept valid XML schema");
    }
}
