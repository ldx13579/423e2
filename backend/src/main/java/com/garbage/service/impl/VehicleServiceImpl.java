package com.garbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.entity.Vehicle;
import com.garbage.mapper.VehicleMapper;
import com.garbage.service.VehicleService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class VehicleServiceImpl extends ServiceImpl<VehicleMapper, Vehicle> implements VehicleService {

    @Override
    public List<Vehicle> getAvailableVehicles() {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vehicle::getStatus, 1)
               .orderByAsc(Vehicle::getId);
        return this.list(wrapper);
    }

    @Override
    public Page<Vehicle> getVehiclePage(Integer pageNum, Integer pageSize, String keyword) {
        Page<Vehicle> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Vehicle::getPlateNumber, keyword)
                   .or()
                   .like(Vehicle::getModel, keyword);
        }
        
        wrapper.orderByDesc(Vehicle::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Vehicle getVehicleById(Long id) {
        return this.getById(id);
    }

    @Override
    public boolean updateVehicleStatus(Long id, Integer status) {
        LambdaUpdateWrapper<Vehicle> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Vehicle::getId, id)
               .set(Vehicle::getStatus, status);
        return this.update(wrapper);
    }
}
