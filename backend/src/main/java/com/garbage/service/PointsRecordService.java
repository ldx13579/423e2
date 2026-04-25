package com.garbage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.dto.ScanPointsDTO;
import com.garbage.entity.PointsRecord;

import java.util.List;

public interface PointsRecordService extends IService<PointsRecord> {
    
    boolean addPoints(ScanPointsDTO dto);
    
    Page<PointsRecord> getUserPointsRecord(Long userId, Integer pageNum, Integer pageSize);
    
    List<PointsRecord> getRecentPointsRecord(Long userId, Integer limit);
}
