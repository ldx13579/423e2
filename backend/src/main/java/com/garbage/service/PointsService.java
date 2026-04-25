package com.garbage.service;

import com.garbage.entity.PointsRecord;
import com.garbage.entity.User;

import java.util.List;

public interface PointsService {
    PointsRecord earnPoints(Long userId, Integer points, String description, Long disposalPointId);
    PointsRecord spendPoints(Long userId, Integer points, String description, String referenceId);
    List<PointsRecord> getUserPointsHistory(Long userId);
    List<PointsRecord> getUserPointsHistoryByType(Long userId, PointsRecord.Type type);
    Integer getUserPoints(Long userId);
    User getUserById(Long userId);
}
