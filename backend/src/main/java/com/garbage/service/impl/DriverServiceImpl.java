package com.garbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.entity.Driver;
import com.garbage.mapper.DriverMapper;
import com.garbage.service.DriverService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class DriverServiceImpl extends ServiceImpl<DriverMapper, Driver> implements DriverService {

    @Override
    public List<Driver> getAvailableDrivers() {
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Driver::getStatus, 1)
               .orderByAsc(Driver::getId);
        return this.list(wrapper);
    }

    @Override
    public Page<Driver> getDriverPage(Integer pageNum, Integer pageSize, String keyword) {
        Page<Driver> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Driver::getName, keyword)
                   .or()
                   .like(Driver::getPhone, keyword);
        }
        
        wrapper.orderByDesc(Driver::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Driver getDriverById(Long id) {
        return this.getById(id);
    }

    @Override
    public boolean updateDriverStatus(Long id, Integer status) {
        LambdaUpdateWrapper<Driver> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Driver::getId, id)
               .set(Driver::getStatus, status);
        return this.update(wrapper);
    }
}
