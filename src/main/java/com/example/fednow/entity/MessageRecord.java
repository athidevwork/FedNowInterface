package com.example.fednow.entity;

import java.time.Instant;
import javax.persistence.*;

@Entity
@Table(name = "message_record")
public class MessageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "CLOB")
    private String payload;

    private String keyId;

    private String messageType;

    private boolean validSignature;

    private Instant receivedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }

    public String getKeyId() { return keyId; }
    public void setKeyId(String keyId) { this.keyId = keyId; }

    public String getMessageType() { return messageType; }
    public void setMessageType(String messageType) { this.messageType = messageType; }

    public boolean isValidSignature() { return validSignature; }
    public void setValidSignature(boolean validSignature) { this.validSignature = validSignature; }

    public Instant getReceivedAt() { return receivedAt; }
    public void setReceivedAt(Instant receivedAt) { this.receivedAt = receivedAt; }
}
