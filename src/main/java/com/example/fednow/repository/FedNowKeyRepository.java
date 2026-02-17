package com.example.fednow.repository;

import com.example.fednow.entity.FedNowKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FedNowKeyRepository extends JpaRepository<FedNowKey, Long> {
    FedNowKey findByKeyId(String keyId);
}
