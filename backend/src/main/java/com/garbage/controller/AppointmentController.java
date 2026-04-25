package com.garbage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.garbage.common.Result;
import com.garbage.dto.AppointmentDTO;
import com.garbage.entity.Appointment;
import com.garbage.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping("/create")
    public Result<Appointment> createAppointment(@RequestBody @Valid AppointmentDTO dto) {
        try {
            Appointment appointment = appointmentService.createAppointment(dto);
            return Result.success("预约成功", appointment);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list/{userId}")
    public Result<Page<Appointment>> getUserAppointments(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Appointment> page = appointmentService.getUserAppointments(userId, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Appointment> getAppointmentDetail(@PathVariable Long id) {
        Appointment appointment = appointmentService.getAppointmentDetail(id);
        return Result.success(appointment);
    }

    @PutMapping("/status/{id}")
    public Result<Boolean> updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String remark) {
        try {
            boolean success = appointmentService.updateAppointmentStatus(id, status, remark);
            return success ? Result.success("状态更新成功", true) : Result.error("状态更新失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/cancel/{id}")
    public Result<Boolean> cancelAppointment(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        try {
            boolean success = appointmentService.cancelAppointment(id, reason);
            return success ? Result.success("取消成功", true) : Result.error("取消失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
