package com.example.fednow.entity;

import java.time.LocalDate;
import javax.persistence.*;

@Entity
@Table(name = "fednow_keys")
public class FedNowKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "key_id", unique = true)
    private String keyId;

    @Lob
    @Column(name = "key_material")
    private String keyMaterial;

    private LocalDate expiry;

    private Boolean local;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getKeyId() { return keyId; }
    public void setKeyId(String keyId) { this.keyId = keyId; }

    public String getKeyMaterial() { return keyMaterial; }
    public void setKeyMaterial(String keyMaterial) { this.keyMaterial = keyMaterial; }

    public LocalDate getExpiry() { return expiry; }
    public void setExpiry(LocalDate expiry) { this.expiry = expiry; }

    public Boolean getLocal() { return local; }
    public void setLocal(Boolean local) { this.local = local; }

}
