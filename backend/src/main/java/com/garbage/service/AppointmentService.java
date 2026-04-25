package com.garbage.service;

import com.garbage.entity.Appointment;
import com.garbage.entity.User;

import java.util.List;

public interface AppointmentService {
    Appointment createAppointment(Appointment appointment);
    Appointment getAppointmentById(Long id);
    List<Appointment> getUserAppointments(Long userId);
    List<Appointment> getWorkerAppointments(User worker);
    List<Appointment> getPendingAppointments();
    List<Appointment> getAppointmentsByStatus(Appointment.Status status);
    Appointment assignAppointment(Long appointmentId, Long workerId);
    Appointment acceptAppointment(Long appointmentId, Long workerId);
    Appointment updateAppointmentStatus(Long appointmentId, Appointment.Status status);
    Appointment cancelAppointment(Long appointmentId, String reason);
    Appointment updateAppointment(Long id, Appointment appointment);
}
