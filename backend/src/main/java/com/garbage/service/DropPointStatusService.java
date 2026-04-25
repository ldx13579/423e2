package com.garbage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.entity.DropPointStatus;

public interface DropPointStatusService extends IService<DropPointStatus> {
    
    DropPointStatus getLatestStatus(Long dropPointId);
    
    void updateStatus(Long dropPointId, Integer fillLevel, Integer status, String remark);
}
