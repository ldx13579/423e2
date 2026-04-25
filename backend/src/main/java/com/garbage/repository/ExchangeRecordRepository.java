package com.garbage.repository;

import com.garbage.entity.ExchangeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExchangeRecordRepository extends JpaRepository<ExchangeRecord, Long> {
    List<ExchangeRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<ExchangeRecord> findByStatusOrderByCreatedAtDesc(ExchangeRecord.Status status);
}
