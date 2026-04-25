package com.garbage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.entity.Driver;

import java.util.List;

public interface DriverService extends IService<Driver> {
    
    List<Driver> getAvailableDrivers();
    
    Page<Driver> getDriverPage(Integer pageNum, Integer pageSize, String keyword);
    
    Driver getDriverById(Long id);
    
    boolean updateDriverStatus(Long id, Integer status);
}
