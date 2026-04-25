package com.garbage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.garbage.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VehicleMapper extends BaseMapper<Vehicle> {
}
