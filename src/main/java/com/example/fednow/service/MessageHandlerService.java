package com.example.fednow.service;


import com.example.fednow.entity.MessageRecord;
import com.example.fednow.repository.MessageRecordRepository;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.Instant;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

@Service
public class MessageHandlerService {

    private final MessageRecordRepository repository;
    private final Logger log = LoggerFactory.getLogger(MessageHandlerService.class);


    public MessageHandlerService(MessageRecordRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void handleIncoming(String payload, String keyId, boolean validSignature) {
        MessageRecord r = new MessageRecord();
        r.setPayload(payload);
        r.setKeyId(keyId);
        r.setValidSignature(validSignature);
        r.setReceivedAt(Instant.now());
        // XML-based messageType inference
        String messageType = inferMessageTypeFromXml(payload);
        // CSD (XSD) validation
        boolean csdValid = true;
        if (isXml(payload)) {
            try {
                SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
                InputStream xsdStream = getClass().getClassLoader().getResourceAsStream("fednow-csd.xsd");
                if (xsdStream != null) {
                    Schema schema = factory.newSchema(new StreamSource(xsdStream));
                    Validator validator = schema.newValidator();
                    validator.validate(new StreamSource(new ByteArrayInputStream(payload.getBytes())));
                } else {
                    log.warn("fednow-csd.xsd not found in resources; skipping schema validation");
                }
            } catch (Exception ex) {
                csdValid = false;
                log.warn("CSD (XSD) validation failed: {}", ex.getMessage());
            }
        }
        if (!csdValid) {
            messageType = "invalid-xml-schema";
        }
        r.setMessageType(messageType);
        repository.save(r);
        log.info("Handled message type {} (validSignature={})", r.getMessageType(), validSignature);
    }
    // Simple check for XML content
    private boolean isXml(String payload) {
        return payload != null && payload.trim().startsWith("<");
    }

    /**
     * Attempts to parse the payload as XML and extract the root element or known ISO20022 message type.
     * Falls back to substring checks if not valid XML.
     */
    private String inferMessageTypeFromXml(String payload) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            dbf.setNamespaceAware(true);
            Document doc = dbf.newDocumentBuilder().parse(new ByteArrayInputStream(payload.getBytes()));
            Element root = doc.getDocumentElement();
            if (root == null) return "unknown";
            String localName = root.getLocalName();
            String nodeName = root.getNodeName();
            // Check for known ISO20022 message types by root element
            if (localName != null) {
                if (localName.equalsIgnoreCase("pacs.009")) return "pacs.009";
                if (localName.equalsIgnoreCase("camt.060")) return "camt.060";
                if (localName.equalsIgnoreCase("camt.052")) return "camt.052";
                if (localName.equalsIgnoreCase("GetAllActiveFedNowKeys")) return "GetAllActiveFedNowKeys";
            }
            if (nodeName != null) {
                if (nodeName.equalsIgnoreCase("pacs.009")) return "pacs.009";
                if (nodeName.equalsIgnoreCase("camt.060")) return "camt.060";
                if (nodeName.equalsIgnoreCase("camt.052")) return "camt.052";
                if (nodeName.equalsIgnoreCase("GetAllActiveFedNowKeys")) return "GetAllActiveFedNowKeys";
            }
            // Try to find message type in child elements (for wrapped messages)
            for (int i = 0; i < root.getChildNodes().getLength(); i++) {
                if (root.getChildNodes().item(i) instanceof Element) {
                    Element child = (Element) root.getChildNodes().item(i);
                    String childName = child.getLocalName();
                    if (childName != null) {
                        if (childName.equalsIgnoreCase("pacs.009")) return "pacs.009";
                        if (childName.equalsIgnoreCase("camt.060")) return "camt.060";
                        if (childName.equalsIgnoreCase("camt.052")) return "camt.052";
                        if (childName.equalsIgnoreCase("GetAllActiveFedNowKeys")) return "GetAllActiveFedNowKeys";
                    }
                }
            }
            // If root is something like Document, check for ISO20022 message type in descendants
            return localName != null ? localName : "unknown";
        } catch (Exception e) {
            // Not valid XML, fallback to substring checks
            if (payload.contains("pacs.009")) return "pacs.009";
            if (payload.contains("camt.060")) return "camt.060";
            if (payload.contains("camt.052")) return "camt.052";
            if (payload.contains("GetAllActiveFedNowKeys")) return "GetAllActiveFedNowKeys";
            return "unknown";
        }
    }
}
