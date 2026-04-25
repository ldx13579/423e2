package com.garbage.repository;

import com.garbage.entity.DisposalPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisposalPointRepository extends JpaRepository<DisposalPoint, Long> {
    
    @Query("SELECT d FROM DisposalPoint d WHERE " +
           "6371 * acos(cos(radians(?1)) * cos(radians(d.latitude)) * " +
           "cos(radians(d.longitude) - radians(?2)) + sin(radians(?1)) * " +
           "sin(radians(d.latitude))) < ?3")
    List<DisposalPoint> findNearbyPoints(Double latitude, Double longitude, Double radius);
    
    List<DisposalPoint> findByFillStatus(DisposalPoint.FillStatus status);
    
    @Query("SELECT d FROM DisposalPoint d WHERE d.fillStatus IN ('HIGH', 'FULL')")
    List<DisposalPoint> findOverFlowPoints();
}
