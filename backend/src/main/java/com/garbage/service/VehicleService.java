package com.garbage.service;

import com.garbage.entity.Vehicle;

import java.util.List;

public interface VehicleService {
    List<Vehicle> getAllVehicles();
    Vehicle getVehicleById(Long id);
    List<Vehicle> getAvailableVehicles();
    List<Vehicle> getVehiclesByType(Vehicle.VehicleType type);
    Vehicle createVehicle(Vehicle vehicle);
    Vehicle updateVehicle(Long id, Vehicle vehicle);
    Vehicle updateVehicleStatus(Long id, Vehicle.Status status);
    Vehicle updateVehicleLocation(Long id, Double latitude, Double longitude);
    void deleteVehicle(Long id);
}
