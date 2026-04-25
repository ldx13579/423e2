package com.garbage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.entity.GarbageType;

import java.util.List;

public interface GarbageTypeService extends IService<GarbageType> {
    
    List<GarbageType> getAllTypes();
}
