package com.garbage.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.dto.AppointmentDTO;
import com.garbage.entity.Appointment;
import com.garbage.mapper.AppointmentMapper;
import com.garbage.service.AppointmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements AppointmentService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Appointment createAppointment(AppointmentDTO dto) {
        if (dto.getAppointmentTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("预约时间不能早于当前时间");
        }

        Appointment appointment = new Appointment();
        BeanUtil.copyProperties(dto, appointment);
        appointment.setStatus(0);

        this.save(appointment);
        return appointment;
    }

    @Override
    public Page<Appointment> getUserAppointments(Long userId, Integer pageNum, Integer pageSize) {
        Page<Appointment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appointment::getUserId, userId)
               .orderByDesc(Appointment::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Appointment getAppointmentDetail(Long id) {
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAppointmentStatus(Long id, Integer status, String remark) {
        Appointment appointment = this.getById(id);
        if (appointment == null) {
            throw new RuntimeException("预约记录不存在");
        }

        appointment.setStatus(status);
        if (remark != null && !remark.isEmpty()) {
            appointment.setRemark(remark);
        }

        if (status == 2) {
            appointment.setCompleteTime(LocalDateTime.now());
        }

        return this.updateById(appointment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelAppointment(Long id, String reason) {
        Appointment appointment = this.getById(id);
        if (appointment == null) {
            throw new RuntimeException("预约记录不存在");
        }

        if (appointment.getStatus() >= 1) {
            throw new RuntimeException("该预约已被接单，无法取消");
        }

        appointment.setStatus(3);
        if (reason != null && !reason.isEmpty()) {
            appointment.setRemark(reason);
        }

        return this.updateById(appointment);
    }
}
