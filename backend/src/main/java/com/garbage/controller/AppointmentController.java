package com.garbage.controller;

import com.garbage.common.Result;
import com.garbage.entity.Appointment;
import com.garbage.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping
    public Result<Appointment> createAppointment(@RequestBody Appointment appointment) {
        try {
            Appointment created = appointmentService.createAppointment(appointment);
            return Result.success("预约成功", created);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Appointment> getAppointmentById(@PathVariable Long id) {
        Appointment appointment = appointmentService.getAppointmentById(id);
        if (appointment == null) {
            return Result.error(404, "预约不存在");
        }
        return Result.success(appointment);
    }

    @GetMapping("/user/{userId}")
    public Result<List<Appointment>> getUserAppointments(@PathVariable Long userId) {
        List<Appointment> appointments = appointmentService.getUserAppointments(userId);
        return Result.success(appointments);
    }

    @GetMapping("/worker/{workerId}")
    public Result<List<Appointment>> getWorkerAppointments(@PathVariable Long workerId) {
        List<Appointment> appointments = appointmentService.getPendingAppointments();
        return Result.success(appointments);
    }

    @GetMapping("/pending")
    public Result<List<Appointment>> getPendingAppointments() {
        List<Appointment> appointments = appointmentService.getPendingAppointments();
        return Result.success(appointments);
    }

    @GetMapping("/status/{status}")
    public Result<List<Appointment>> getAppointmentsByStatus(@PathVariable Appointment.Status status) {
        List<Appointment> appointments = appointmentService.getAppointmentsByStatus(status);
        return Result.success(appointments);
    }

    @PutMapping("/{id}/assign")
    public Result<Appointment> assignAppointment(
            @PathVariable Long id,
            @RequestParam Long workerId) {
        try {
            Appointment appointment = appointmentService.assignAppointment(id, workerId);
            return Result.success("派单成功", appointment);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/accept")
    public Result<Appointment> acceptAppointment(
            @PathVariable Long id,
            @RequestParam Long workerId) {
        try {
            Appointment appointment = appointmentService.acceptAppointment(id, workerId);
            return Result.success("接单成功", appointment);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result<Appointment> updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam Appointment.Status status) {
        try {
            Appointment appointment = appointmentService.updateAppointmentStatus(id, status);
            return Result.success("状态更新成功", appointment);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public Result<Appointment> cancelAppointment(
            @PathVariable Long id,
            @RequestBody(required = false) CancelRequest request) {
        try {
            String reason = request != null ? request.getReason() : null;
            Appointment appointment = appointmentService.cancelAppointment(id, reason);
            return Result.success("取消成功", appointment);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Appointment> updateAppointment(@PathVariable Long id, @RequestBody Appointment appointment) {
        try {
            Appointment updated = appointmentService.updateAppointment(id, appointment);
            return Result.success("更新成功", updated);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    public static class CancelRequest {
        private String reason;

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
