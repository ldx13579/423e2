package com.garbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.dto.ScanPointsDTO;
import com.garbage.entity.DropPoint;
import com.garbage.entity.PointsRecord;
import com.garbage.entity.User;
import com.garbage.mapper.PointsRecordMapper;
import com.garbage.service.DropPointService;
import com.garbage.service.PointsRecordService;
import com.garbage.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PointsRecordServiceImpl extends ServiceImpl<PointsRecordMapper, PointsRecord> implements PointsRecordService {

    @Autowired
    private UserService userService;

    @Autowired
    private DropPointService dropPointService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addPoints(ScanPointsDTO dto) {
        User user = userService.getUserById(dto.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        DropPoint dropPoint = dropPointService.getById(dto.getDropPointId());
        if (dropPoint == null) {
            throw new RuntimeException("投放点不存在");
        }

        BigDecimal points = dto.getPoints();
        if (points == null || points.compareTo(BigDecimal.ZERO) <= 0) {
            points = new BigDecimal("10");
        }

        String description = dto.getDescription();
        if (description == null || description.isEmpty()) {
            description = "在" + dropPoint.getName() + "正确分类投放垃圾";
        }

        boolean success = userService.updatePoints(dto.getUserId(), points, 1);
        if (!success) {
            throw new RuntimeException("更新用户积分失败");
        }

        PointsRecord record = new PointsRecord();
        record.setUserId(dto.getUserId());
        record.setPoints(points);
        record.setType(1);
        record.setDescription(description);
        record.setDropPointId(dto.getDropPointId());
        record.setOperationTime(LocalDateTime.now());

        return this.save(record);
    }

    @Override
    public Page<PointsRecord> getUserPointsRecord(Long userId, Integer pageNum, Integer pageSize) {
        Page<PointsRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsRecord::getUserId, userId)
               .orderByDesc(PointsRecord::getOperationTime);
        return this.page(page, wrapper);
    }

    @Override
    public List<PointsRecord> getRecentPointsRecord(Long userId, Integer limit) {
        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsRecord::getUserId, userId)
               .orderByDesc(PointsRecord::getOperationTime)
               .last("LIMIT " + limit);
        return this.list(wrapper);
    }
}
