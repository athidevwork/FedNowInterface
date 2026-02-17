package com.example.fednow.service;

import com.example.fednow.entity.FedNowKey;
import com.example.fednow.repository.FedNowKeyRepository;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.PostConstruct;
import org.springframework.stereotype.Service;

@Service
public class KeyService {

    private final FedNowKeyRepository repository;
    // in-memory store for active keys
    private final Map<String, FedNowKey> activeKeys = new ConcurrentHashMap<>();

    public KeyService(FedNowKeyRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void init() {
        // load keys from DB into memory
        repository.findAll().forEach(k -> activeKeys.put(k.getKeyId(), k));
    }

    public Collection<FedNowKey> getActiveKeys() {
        return activeKeys.values();
    }

    public FedNowKey saveLocalKey(String keyId, String keyMaterial, LocalDate expiry) {
        FedNowKey k = new FedNowKey();
        k.setKeyId(keyId);
        k.setKeyMaterial(keyMaterial);
        k.setExpiry(expiry);
        k.setLocal(true);
        FedNowKey saved = repository.save(k);
        activeKeys.put(saved.getKeyId(), saved);
        return saved;
    }

    public FedNowKey addKey(FedNowKey key) {
        FedNowKey saved = repository.save(key);
        activeKeys.put(saved.getKeyId(), saved);
        return saved;
    }

    public void refreshKeysFromFedNow() {
        // placeholder: in real implementation, publish GetAllActiveFedNowKeys request
        // and consume the response; here we simulate receiving a new key and saving it
        FedNowKey k = new FedNowKey();
        k.setKeyId("refreshed-" + System.currentTimeMillis());
        k.setKeyMaterial("REFRESHED-MATERIAL");
        k.setExpiry(LocalDate.now().plusDays(365));
        k.setLocal(false);
        FedNowKey saved = repository.save(k);
        activeKeys.put(saved.getKeyId(), saved);
    }
}
