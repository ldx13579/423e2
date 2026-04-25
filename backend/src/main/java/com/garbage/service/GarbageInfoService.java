package com.garbage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.entity.GarbageInfo;

import java.util.List;

public interface GarbageInfoService extends IService<GarbageInfo> {
    
    Page<GarbageInfo> getGarbagePage(Integer pageNum, Integer pageSize, Long typeId, String keyword);
    
    List<GarbageInfo> searchGarbage(String keyword);
    
    GarbageInfo getGarbageDetail(Long id);
    
    void incrementSearchCount(Long id);
}
