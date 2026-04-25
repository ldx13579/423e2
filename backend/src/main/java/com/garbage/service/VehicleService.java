package com.garbage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.entity.Vehicle;

import java.util.List;

public interface VehicleService extends IService<Vehicle> {
    
    List<Vehicle> getAvailableVehicles();
    
    Page<Vehicle> getVehiclePage(Integer pageNum, Integer pageSize, String keyword);
    
    Vehicle getVehicleById(Long id);
    
    boolean updateVehicleStatus(Long id, Integer status);
}
