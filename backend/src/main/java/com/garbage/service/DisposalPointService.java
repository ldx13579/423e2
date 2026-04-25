package com.garbage.service;

import com.garbage.entity.DisposalPoint;

import java.util.List;

public interface DisposalPointService {
    List<DisposalPoint> getAllPoints();
    DisposalPoint getPointById(Long id);
    List<DisposalPoint> getNearbyPoints(Double latitude, Double longitude, Double radius);
    DisposalPoint updateFillStatus(Long id, DisposalPoint.FillStatus status);
    DisposalPoint createPoint(DisposalPoint point);
    DisposalPoint updatePoint(Long id, DisposalPoint point);
    void deletePoint(Long id);
}
