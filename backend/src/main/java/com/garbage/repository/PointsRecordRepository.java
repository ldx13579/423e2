package com.garbage.repository;

import com.garbage.entity.PointsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointsRecordRepository extends JpaRepository<PointsRecord, Long> {
    List<PointsRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<PointsRecord> findByUserIdAndTypeOrderByCreatedAtDesc(Long userId, PointsRecord.Type type);
}
