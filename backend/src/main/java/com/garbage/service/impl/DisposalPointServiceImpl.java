package com.garbage.service.impl;

import com.garbage.entity.DisposalPoint;
import com.garbage.repository.DisposalPointRepository;
import com.garbage.service.DisposalPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DisposalPointServiceImpl implements DisposalPointService {

    @Autowired
    private DisposalPointRepository disposalPointRepository;

    @Override
    public List<DisposalPoint> getAllPoints() {
        return disposalPointRepository.findAll();
    }

    @Override
    public DisposalPoint getPointById(Long id) {
        Optional<DisposalPoint> point = disposalPointRepository.findById(id);
        return point.orElse(null);
    }

    @Override
    public List<DisposalPoint> getNearbyPoints(Double latitude, Double longitude, Double radius) {
        if (radius == null) {
            radius = 3.0;
        }
        return disposalPointRepository.findNearbyPoints(latitude, longitude, radius);
    }

    @Override
    public DisposalPoint updateFillStatus(Long id, DisposalPoint.FillStatus status) {
        Optional<DisposalPoint> pointOpt = disposalPointRepository.findById(id);
        if (pointOpt.isPresent()) {
            DisposalPoint point = pointOpt.get();
            point.setFillStatus(status);
            point.setLastUpdateTime(LocalDateTime.now());
            return disposalPointRepository.save(point);
        }
        return null;
    }

    @Override
    public DisposalPoint createPoint(DisposalPoint point) {
        return disposalPointRepository.save(point);
    }

    @Override
    public DisposalPoint updatePoint(Long id, DisposalPoint point) {
        Optional<DisposalPoint> existingPointOpt = disposalPointRepository.findById(id);
        if (existingPointOpt.isPresent()) {
            DisposalPoint existingPoint = existingPointOpt.get();
            existingPoint.setName(point.getName());
            existingPoint.setAddress(point.getAddress());
            existingPoint.setLatitude(point.getLatitude());
            existingPoint.setLongitude(point.getLongitude());
            existingPoint.setOpenTime(point.getOpenTime());
            existingPoint.setCloseTime(point.getCloseTime());
            existingPoint.setFillStatus(point.getFillStatus());
            existingPoint.setImage(point.getImage());
            existingPoint.setDescription(point.getDescription());
            existingPoint.setLastUpdateTime(LocalDateTime.now());
            return disposalPointRepository.save(existingPoint);
        }
        return null;
    }

    @Override
    public void deletePoint(Long id) {
        disposalPointRepository.deleteById(id);
    }
}
