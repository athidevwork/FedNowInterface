package com.example.fednow.repository;

import com.example.fednow.entity.MessageRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRecordRepository extends JpaRepository<MessageRecord, Long> {
}
