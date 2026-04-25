package com.garbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.entity.GarbageType;
import com.garbage.mapper.GarbageTypeMapper;
import com.garbage.service.GarbageTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GarbageTypeServiceImpl extends ServiceImpl<GarbageTypeMapper, GarbageType> implements GarbageTypeService {

    @Override
    public List<GarbageType> getAllTypes() {
        LambdaQueryWrapper<GarbageType> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(GarbageType::getSort);
        return this.list(wrapper);
    }
}
