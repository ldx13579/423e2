package com.garbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.entity.DropPointStatus;
import com.garbage.mapper.DropPointStatusMapper;
import com.garbage.service.DropPointStatusService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DropPointStatusServiceImpl extends ServiceImpl<DropPointStatusMapper, DropPointStatus> implements DropPointStatusService {

    @Override
    public DropPointStatus getLatestStatus(Long dropPointId) {
        LambdaQueryWrapper<DropPointStatus> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DropPointStatus::getDropPointId, dropPointId)
               .orderByDesc(DropPointStatus::getLastUpdateTime)
               .last("LIMIT 1");
        return this.getOne(wrapper);
    }

    @Override
    public void updateStatus(Long dropPointId, Integer fillLevel, Integer status, String remark) {
        DropPointStatus dropPointStatus = new DropPointStatus();
        dropPointStatus.setDropPointId(dropPointId);
        dropPointStatus.setFillLevel(fillLevel);
        dropPointStatus.setStatus(status);
        dropPointStatus.setRemark(remark);
        dropPointStatus.setLastUpdateTime(LocalDateTime.now());
        this.save(dropPointStatus);
    }
}
