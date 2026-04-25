package com.garbage.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.dto.AssignTaskDTO;
import com.garbage.dto.CreateCollectionTaskDTO;
import com.garbage.entity.*;
import com.garbage.mapper.CollectionTaskMapper;
import com.garbage.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class CollectionTaskServiceImpl extends ServiceImpl<CollectionTaskMapper, CollectionTask> implements CollectionTaskService {

    @Autowired
    private DropPointService dropPointService;

    @Autowired
    private DropPointStatusService dropPointStatusService;

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private DriverService driverService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CollectionTask createTask(CreateCollectionTaskDTO dto) {
        DropPoint dropPoint = dropPointService.getById(dto.getDropPointId());
        if (dropPoint == null) {
            throw new RuntimeException("投放点不存在");
        }
        if (dropPoint.getStatus() != 1) {
            throw new RuntimeException("投放点已禁用");
        }

        Integer fillLevel = dto.getFillLevel();
        if (fillLevel == null) {
            DropPointStatus status = dropPointStatusService.getLatestStatus(dto.getDropPointId());
            fillLevel = status != null ? status.getFillLevel() : 0;
        }

        LocalDateTime appointmentTime = dto.getAppointmentTime();
        if (appointmentTime == null) {
            appointmentTime = LocalDateTime.now().plusHours(1);
        }
        if (appointmentTime.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("预约时间不能早于当前时间");
        }

        CollectionTask task = new CollectionTask();
        task.setTaskNo(generateTaskNo());
        task.setDropPointId(dto.getDropPointId());
        task.setFillLevel(fillLevel);
        task.setAppointmentTime(appointmentTime);
        task.setStatus(0);
        task.setRemark(dto.getRemark());
        task.setRoute(dto.getRoute());

        this.save(task);
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CollectionTask assignTask(AssignTaskDTO dto) {
        CollectionTask task = this.getById(dto.getTaskId());
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (task.getStatus() != 0) {
            throw new RuntimeException("任务状态不允许分配");
        }

        Vehicle vehicle = vehicleService.getVehicleById(dto.getVehicleId());
        if (vehicle == null) {
            throw new RuntimeException("车辆不存在");
        }
        if (vehicle.getStatus() != 1) {
            throw new RuntimeException("车辆不可用，当前状态：" + getVehicleStatusText(vehicle.getStatus()));
        }

        Driver driver = driverService.getDriverById(dto.getDriverId());
        if (driver == null) {
            throw new RuntimeException("司机不存在");
        }
        if (driver.getStatus() != 1) {
            throw new RuntimeException("司机不可用，当前状态：" + getDriverStatusText(driver.getStatus()));
        }

        LocalDateTime appointmentTime = dto.getAppointmentTime();
        if (appointmentTime != null) {
            if (appointmentTime.isBefore(LocalDateTime.now())) {
                throw new RuntimeException("预约时间不能早于当前时间");
            }
        } else {
            appointmentTime = LocalDateTime.now().plusHours(1);
        }

        task.setVehicleId(dto.getVehicleId());
        task.setDriverId(dto.getDriverId());
        task.setAppointmentTime(appointmentTime);
        task.setStatus(1);
        if (StringUtils.hasText(dto.getRemark())) {
            task.setRemark(dto.getRemark());
        }

        vehicleService.updateVehicleStatus(dto.getVehicleId(), 2);
        driverService.updateDriverStatus(dto.getDriverId(), 2);

        this.updateById(task);
        return task;
    }

    @Override
    public Page<CollectionTask> getTaskPage(Integer pageNum, Integer pageSize, Integer status, String keyword) {
        Page<CollectionTask> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CollectionTask> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(CollectionTask::getStatus, status);
        }
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(CollectionTask::getTaskNo, keyword)
                   .or()
                   .like(CollectionTask::getRemark, keyword);
        }
        
        wrapper.orderByDesc(CollectionTask::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public CollectionTask getTaskDetail(Long id) {
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startTask(Long id) {
        CollectionTask task = this.getById(id);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (task.getStatus() != 1) {
            throw new RuntimeException("任务状态不允许开始");
        }

        LambdaUpdateWrapper<CollectionTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(CollectionTask::getId, id)
               .set(CollectionTask::getStatus, 2)
               .set(CollectionTask::getActualStartTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeTask(Long id, String remark) {
        CollectionTask task = this.getById(id);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (task.getStatus() != 2) {
            throw new RuntimeException("任务状态不允许完成");
        }

        LambdaUpdateWrapper<CollectionTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(CollectionTask::getId, id)
               .set(CollectionTask::getStatus, 3)
               .set(CollectionTask::getActualEndTime, LocalDateTime.now());
        
        if (StringUtils.hasText(remark)) {
            wrapper.set(CollectionTask::getRemark, remark);
        }
        
        boolean success = this.update(wrapper);
        
        if (success && task.getVehicleId() != null) {
            vehicleService.updateVehicleStatus(task.getVehicleId(), 1);
        }
        if (success && task.getDriverId() != null) {
            driverService.updateDriverStatus(task.getDriverId(), 1);
        }
        
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelTask(Long id, String reason) {
        CollectionTask task = this.getById(id);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (task.getStatus() >= 2) {
            throw new RuntimeException("任务已开始，无法取消");
        }

        LambdaUpdateWrapper<CollectionTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(CollectionTask::getId, id)
               .set(CollectionTask::getStatus, 4);
        
        if (StringUtils.hasText(reason)) {
            wrapper.set(CollectionTask::getRemark, reason);
        }
        
        boolean success = this.update(wrapper);
        
        if (success && task.getVehicleId() != null && task.getStatus() == 1) {
            vehicleService.updateVehicleStatus(task.getVehicleId(), 1);
        }
        if (success && task.getDriverId() != null && task.getStatus() == 1) {
            driverService.updateDriverStatus(task.getDriverId(), 1);
        }
        
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoGenerateTasks() {
        LambdaQueryWrapper<DropPointStatus> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(DropPointStatus::getFillLevel, 80)
               .eq(DropPointStatus::getStatus, 1)
               .orderByDesc(DropPointStatus::getFillLevel);
        
        List<DropPointStatus> statusList = dropPointStatusService.list(wrapper);
        
        for (DropPointStatus status : statusList) {
            LambdaQueryWrapper<CollectionTask> taskWrapper = new LambdaQueryWrapper<>();
            taskWrapper.eq(CollectionTask::getDropPointId, status.getDropPointId())
                       .in(CollectionTask::getStatus, 0, 1, 2);
            
            if (this.count(taskWrapper) == 0) {
                CreateCollectionTaskDTO dto = new CreateCollectionTaskDTO();
                dto.setDropPointId(status.getDropPointId());
                dto.setFillLevel(status.getFillLevel());
                dto.setRemark("系统自动生成，满溢程度：" + status.getFillLevel() + "%");
                
                try {
                    this.createTask(dto);
                } catch (Exception e) {
                    log.error("自动生成清运任务失败，投放点ID：" + status.getDropPointId(), e);
                }
            }
        }
    }

    private String generateTaskNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = IdUtil.randomUUID().substring(0, 6).toUpperCase();
        return "CT" + dateStr + randomStr;
    }

    private String getVehicleStatusText(Integer status) {
        switch (status) {
            case 0: return "禁用";
            case 1: return "空闲";
            case 2: return "作业中";
            default: return "未知";
        }
    }

    private String getDriverStatusText(Integer status) {
        switch (status) {
            case 0: return "禁用";
            case 1: return "空闲";
            case 2: return "作业中";
            default: return "未知";
        }
    }
}
