package com.example.fednow.security;

import com.example.fednow.entity.FedNowKey;
import com.example.fednow.repository.FedNowKeyRepository;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SigningService {

    private final FedNowKeyRepository keyRepository;
    private final com.example.fednow.service.KeyService keyService;
    private final Logger log = LoggerFactory.getLogger(SigningService.class);

    public SigningService(FedNowKeyRepository keyRepository, com.example.fednow.service.KeyService keyService) {
        this.keyRepository = keyRepository;
        this.keyService = keyService;
    }

    public String createAndSaveKey(int bits, boolean local, int validDays) {
        try {
            var pair = CryptoUtil.generateRsaKeyPair(bits);
            String pub = CryptoUtil.encodePublicKey(pair.getPublic());
            String priv = CryptoUtil.encodePrivateKey(pair.getPrivate());
            String keyId = UUID.randomUUID().toString();
            FedNowKey k = new FedNowKey();
            k.setKeyId(keyId);
            // store both keys concatenated with a separator for simplicity: pub::priv
            k.setKeyMaterial(pub + "::" + priv);
            k.setExpiry(LocalDate.now().plusDays(validDays));
            k.setLocal(local);
            FedNowKey saved = keyRepository.save(k);
            // ensure in-memory key cache is updated
            try {
                keyService.addKey(saved);
            } catch (Exception ex) {
                log.warn("Failed to register key in KeyService cache", ex);
            }
            return saved.getKeyId();
        } catch (GeneralSecurityException e) {
            log.error("Failed to generate key", e);
            throw new RuntimeException(e);
        }
    }

    public Optional<String> signMessage(String keyId, byte[] data) {
        return keyRepository.findAll().stream()
                .filter(k -> keyId.equals(k.getKeyId()))
                .findFirst()
                .flatMap(k -> {
                    try {
                        String[] parts = k.getKeyMaterial() != null ? k.getKeyMaterial().split("::") : new String[0];
                        if (parts.length < 2 || parts[1] == null || parts[1].isBlank()) {
                            log.warn("No private key material available for keyId {}", keyId);
                            return Optional.empty();
                        }
                        PrivateKey priv = CryptoUtil.decodePrivateKey(parts[1]);
                        String sig = CryptoUtil.sign(priv, data);
                        return Optional.of(sig);
                    } catch (Exception e) {
                        log.error("sign error", e);
                        return Optional.empty();
                    }
                });
    }

    public boolean verifyMessage(String keyId, byte[] data, String signature) {
        try {
            FedNowKey k = keyRepository.findByKeyId(keyId);
            if (k == null) return false;
            String[] parts = k.getKeyMaterial().split("::");
            PublicKey pub = CryptoUtil.decodePublicKey(parts[0]);
            return CryptoUtil.verify(pub, data, signature);
        } catch (Exception e) {
            log.error("verify error", e);
            return false;
        }
    }
}
