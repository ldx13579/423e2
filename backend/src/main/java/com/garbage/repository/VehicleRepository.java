package com.garbage.repository;

import com.garbage.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByStatusOrderByCreatedAtDesc(Vehicle.Status status);
    List<Vehicle> findByType(Vehicle.VehicleType type);
}
