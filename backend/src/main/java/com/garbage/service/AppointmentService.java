package com.garbage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.dto.AppointmentDTO;
import com.garbage.entity.Appointment;

public interface AppointmentService extends IService<Appointment> {
    
    Appointment createAppointment(AppointmentDTO dto);
    
    Page<Appointment> getUserAppointments(Long userId, Integer pageNum, Integer pageSize);
    
    Appointment getAppointmentDetail(Long id);
    
    boolean updateAppointmentStatus(Long id, Integer status, String remark);
    
    boolean cancelAppointment(Long id, String reason);
}
