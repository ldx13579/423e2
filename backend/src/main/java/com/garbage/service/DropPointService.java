package com.garbage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.entity.DropPoint;
import com.garbage.vo.DropPointVO;

import java.util.List;

public interface DropPointService extends IService<DropPoint> {
    
    List<DropPointVO> getAllDropPoints();
    
    Page<DropPointVO> getDropPointPage(Integer pageNum, Integer pageSize, String keyword);
    
    DropPointVO getDropPointDetail(Long id);
    
    DropPointVO getDropPointWithStatus(Long dropPointId);
}
