package com.garbage.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.entity.DropPoint;
import com.garbage.entity.DropPointStatus;
import com.garbage.mapper.DropPointMapper;
import com.garbage.service.DropPointService;
import com.garbage.service.DropPointStatusService;
import com.garbage.vo.DropPointVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DropPointServiceImpl extends ServiceImpl<DropPointMapper, DropPoint> implements DropPointService {

    @Autowired
    private DropPointStatusService dropPointStatusService;

    @Override
    public List<DropPointVO> getAllDropPoints() {
        LambdaQueryWrapper<DropPoint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DropPoint::getStatus, 1);
        List<DropPoint> dropPoints = this.list(wrapper);
        
        return dropPoints.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<DropPointVO> getDropPointPage(Integer pageNum, Integer pageSize, String keyword) {
        Page<DropPoint> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DropPoint> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(DropPoint::getName, keyword)
                   .or()
                   .like(DropPoint::getAddress, keyword);
        }
        
        wrapper.orderByAsc(DropPoint::getId);
        Page<DropPoint> dropPointPage = this.page(page, wrapper);
        
        Page<DropPointVO> voPage = new Page<>();
        BeanUtil.copyProperties(dropPointPage, voPage);
        
        List<DropPointVO> voList = dropPointPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public DropPointVO getDropPointDetail(Long id) {
        DropPoint dropPoint = this.getById(id);
        if (dropPoint == null) {
            return null;
        }
        return convertToVO(dropPoint);
    }

    @Override
    public DropPointVO getDropPointWithStatus(Long dropPointId) {
        DropPoint dropPoint = this.getById(dropPointId);
        if (dropPoint == null) {
            return null;
        }
        return convertToVO(dropPoint);
    }

    private DropPointVO convertToVO(DropPoint dropPoint) {
        DropPointVO vo = new DropPointVO();
        BeanUtil.copyProperties(dropPoint, vo);
        
        DropPointStatus status = dropPointStatusService.getLatestStatus(dropPoint.getId());
        if (status != null) {
            vo.setFillLevel(status.getFillLevel());
            vo.setStatusCode(status.getStatus());
            
            switch (status.getStatus()) {
                case 0:
                    vo.setStatusText("正常");
                    break;
                case 1:
                    vo.setStatusText("满溢");
                    break;
                case 2:
                    vo.setStatusText("故障");
                    break;
                default:
                    vo.setStatusText("未知");
            }
        } else {
            vo.setFillLevel(0);
            vo.setStatusCode(0);
            vo.setStatusText("正常");
        }
        
        return vo;
    }
}
