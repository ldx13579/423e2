package com.garbage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.garbage.common.Result;
import com.garbage.entity.Vehicle;
import com.garbage.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping("/available")
    public Result<List<Vehicle>> getAvailableVehicles() {
        List<Vehicle> list = vehicleService.getAvailableVehicles();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<Vehicle>> getVehiclePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        Page<Vehicle> page = vehicleService.getVehiclePage(pageNum, pageSize, keyword);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Vehicle> getVehicleById(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        return Result.success(vehicle);
    }

    @PostMapping
    public Result<Boolean> addVehicle(@RequestBody Vehicle vehicle) {
        boolean success = vehicleService.save(vehicle);
        return success ? Result.success("添加成功", true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> updateVehicle(@RequestBody Vehicle vehicle) {
        boolean success = vehicleService.updateById(vehicle);
        return success ? Result.success("更新成功", true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteVehicle(@PathVariable Long id) {
        boolean success = vehicleService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }

    @PutMapping("/status/{id}")
    public Result<Boolean> updateVehicleStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = vehicleService.updateVehicleStatus(id, status);
        return success ? Result.success("状态更新成功", true) : Result.error("状态更新失败");
    }
}
