package com.garbage.service.impl;

import com.garbage.entity.Vehicle;
import com.garbage.repository.VehicleRepository;
import com.garbage.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Override
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    @Override
    public Vehicle getVehicleById(Long id) {
        Optional<Vehicle> vehicleOpt = vehicleRepository.findById(id);
        return vehicleOpt.orElse(null);
    }

    @Override
    public List<Vehicle> getAvailableVehicles() {
        return vehicleRepository.findByStatusOrderByCreatedAtDesc(Vehicle.Status.AVAILABLE);
    }

    @Override
    public List<Vehicle> getVehiclesByType(Vehicle.VehicleType type) {
        return vehicleRepository.findByType(type);
    }

    @Override
    @Transactional
    public Vehicle createVehicle(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    @Override
    @Transactional
    public Vehicle updateVehicle(Long id, Vehicle vehicle) {
        Optional<Vehicle> existingOpt = vehicleRepository.findById(id);
        if (!existingOpt.isPresent()) {
            return null;
        }
        
        Vehicle existing = existingOpt.get();
        existing.setPlateNumber(vehicle.getPlateNumber());
        existing.setModel(vehicle.getModel());
        existing.setType(vehicle.getType());
        existing.setCapacity(vehicle.getCapacity());
        existing.setStatus(vehicle.getStatus());
        existing.setDriverName(vehicle.getDriverName());
        existing.setDriverPhone(vehicle.getDriverPhone());
        
        return vehicleRepository.save(existing);
    }

    @Override
    @Transactional
    public Vehicle updateVehicleStatus(Long id, Vehicle.Status status) {
        Optional<Vehicle> vehicleOpt = vehicleRepository.findById(id);
        if (vehicleOpt.isPresent()) {
            Vehicle vehicle = vehicleOpt.get();
            vehicle.setStatus(status);
            return vehicleRepository.save(vehicle);
        }
        return null;
    }

    @Override
    @Transactional
    public Vehicle updateVehicleLocation(Long id, Double latitude, Double longitude) {
        Optional<Vehicle> vehicleOpt = vehicleRepository.findById(id);
        if (vehicleOpt.isPresent()) {
            Vehicle vehicle = vehicleOpt.get();
            vehicle.setCurrentLatitude(latitude);
            vehicle.setCurrentLongitude(longitude);
            return vehicleRepository.save(vehicle);
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteVehicle(Long id) {
        vehicleRepository.deleteById(id);
    }
}
