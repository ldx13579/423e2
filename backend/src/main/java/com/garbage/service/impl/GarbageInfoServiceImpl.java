package com.garbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.entity.GarbageInfo;
import com.garbage.mapper.GarbageInfoMapper;
import com.garbage.service.GarbageInfoService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class GarbageInfoServiceImpl extends ServiceImpl<GarbageInfoMapper, GarbageInfo> implements GarbageInfoService {

    @Override
    public Page<GarbageInfo> getGarbagePage(Integer pageNum, Integer pageSize, Long typeId, String keyword) {
        Page<GarbageInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<GarbageInfo> wrapper = new LambdaQueryWrapper<>();
        
        if (typeId != null) {
            wrapper.eq(GarbageInfo::getTypeId, typeId);
        }
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(GarbageInfo::getName, keyword)
                   .or()
                   .like(GarbageInfo::getDescription, keyword);
        }
        
        wrapper.orderByDesc(GarbageInfo::getSearchCount);
        return this.page(page, wrapper);
    }

    @Override
    public List<GarbageInfo> searchGarbage(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return this.list(new LambdaQueryWrapper<GarbageInfo>()
                    .orderByDesc(GarbageInfo::getSearchCount)
                    .last("LIMIT 10"));
        }
        
        LambdaQueryWrapper<GarbageInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(GarbageInfo::getName, keyword)
               .or()
               .like(GarbageInfo::getDescription, keyword)
               .orderByDesc(GarbageInfo::getSearchCount);
        
        return this.list(wrapper);
    }

    @Override
    public GarbageInfo getGarbageDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public void incrementSearchCount(Long id) {
        LambdaUpdateWrapper<GarbageInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(GarbageInfo::getId, id)
               .setSql("search_count = search_count + 1");
        this.update(wrapper);
    }
}
