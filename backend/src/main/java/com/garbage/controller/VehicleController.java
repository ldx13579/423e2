package com.garbage.controller;

import com.garbage.common.Result;
import com.garbage.entity.Vehicle;
import com.garbage.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    public Result<List<Vehicle>> getAllVehicles() {
        List<Vehicle> vehicles = vehicleService.getAllVehicles();
        return Result.success(vehicles);
    }

    @GetMapping("/{id}")
    public Result<Vehicle> getVehicleById(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        if (vehicle == null) {
            return Result.error(404, "车辆不存在");
        }
        return Result.success(vehicle);
    }

    @GetMapping("/available")
    public Result<List<Vehicle>> getAvailableVehicles() {
        List<Vehicle> vehicles = vehicleService.getAvailableVehicles();
        return Result.success(vehicles);
    }

    @GetMapping("/type/{type}")
    public Result<List<Vehicle>> getVehiclesByType(@PathVariable Vehicle.VehicleType type) {
        List<Vehicle> vehicles = vehicleService.getVehiclesByType(type);
        return Result.success(vehicles);
    }

    @PostMapping
    public Result<Vehicle> createVehicle(@RequestBody Vehicle vehicle) {
        Vehicle created = vehicleService.createVehicle(vehicle);
        return Result.success("创建成功", created);
    }

    @PutMapping("/{id}")
    public Result<Vehicle> updateVehicle(@PathVariable Long id, @RequestBody Vehicle vehicle) {
        Vehicle updated = vehicleService.updateVehicle(id, vehicle);
        if (updated == null) {
            return Result.error(404, "车辆不存在");
        }
        return Result.success("更新成功", updated);
    }

    @PutMapping("/{id}/status")
    public Result<Vehicle> updateVehicleStatus(
            @PathVariable Long id,
            @RequestParam Vehicle.Status status) {
        Vehicle vehicle = vehicleService.updateVehicleStatus(id, status);
        if (vehicle == null) {
            return Result.error(404, "车辆不存在");
        }
        return Result.success("状态更新成功", vehicle);
    }

    @PutMapping("/{id}/location")
    public Result<Vehicle> updateVehicleLocation(
            @PathVariable Long id,
            @RequestParam Double latitude,
            @RequestParam Double longitude) {
        Vehicle vehicle = vehicleService.updateVehicleLocation(id, latitude, longitude);
        if (vehicle == null) {
            return Result.error(404, "车辆不存在");
        }
        return Result.success("位置更新成功", vehicle);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return Result.success();
    }
}
