package com.garbage.service.impl;

import com.garbage.entity.Appointment;
import com.garbage.entity.User;
import com.garbage.repository.AppointmentRepository;
import com.garbage.repository.UserRepository;
import com.garbage.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public Appointment createAppointment(Appointment appointment) {
        appointment.setStatus(Appointment.Status.PENDING);
        return appointmentRepository.save(appointment);
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        return appointmentOpt.orElse(null);
    }

    @Override
    public List<Appointment> getUserAppointments(Long userId) {
        return appointmentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<Appointment> getWorkerAppointments(User worker) {
        return appointmentRepository.findByAssignedWorkerOrderByCreatedAtDesc(worker);
    }

    @Override
    public List<Appointment> getPendingAppointments() {
        return appointmentRepository.findByAssignedWorkerIsNullOrderByCreatedAtDesc();
    }

    @Override
    public List<Appointment> getAppointmentsByStatus(Appointment.Status status) {
        return appointmentRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    @Transactional
    public Appointment assignAppointment(Long appointmentId, Long workerId) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        Optional<User> workerOpt = userRepository.findById(workerId);
        
        if (!appointmentOpt.isPresent()) {
            throw new IllegalArgumentException("预约不存在");
        }
        
        if (!workerOpt.isPresent()) {
            throw new IllegalArgumentException("工作人员不存在");
        }
        
        User worker = workerOpt.get();
        if (worker.getRole() != User.Role.WORKER && worker.getRole() != User.Role.ADMIN) {
            throw new IllegalArgumentException("该用户不是工作人员");
        }
        
        Appointment appointment = appointmentOpt.get();
        appointment.setAssignedWorker(worker);
        appointment.setStatus(Appointment.Status.ASSIGNED);
        
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment acceptAppointment(Long appointmentId, Long workerId) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        Optional<User> workerOpt = userRepository.findById(workerId);
        
        if (!appointmentOpt.isPresent()) {
            throw new IllegalArgumentException("预约不存在");
        }
        
        if (!workerOpt.isPresent()) {
            throw new IllegalArgumentException("工作人员不存在");
        }
        
        Appointment appointment = appointmentOpt.get();
        User worker = workerOpt.get();
        
        if (appointment.getAssignedWorker() != null && !appointment.getAssignedWorker().getId().equals(workerId)) {
            throw new IllegalArgumentException("该预约已分配给其他工作人员");
        }
        
        appointment.setAssignedWorker(worker);
        appointment.setStatus(Appointment.Status.ACCEPTED);
        
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment updateAppointmentStatus(Long appointmentId, Appointment.Status status) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        
        if (!appointmentOpt.isPresent()) {
            throw new IllegalArgumentException("预约不存在");
        }
        
        Appointment appointment = appointmentOpt.get();
        appointment.setStatus(status);
        
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment cancelAppointment(Long appointmentId, String reason) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        
        if (!appointmentOpt.isPresent()) {
            throw new IllegalArgumentException("预约不存在");
        }
        
        Appointment appointment = appointmentOpt.get();
        
        if (appointment.getStatus() == Appointment.Status.COMPLETED) {
            throw new IllegalArgumentException("已完成的预约不能取消");
        }
        
        appointment.setStatus(Appointment.Status.CANCELLED);
        if (reason != null && !reason.isEmpty()) {
            appointment.setRemark(reason);
        }
        
        return appointmentRepository.save(appointment);
    }

    @Override
    @Transactional
    public Appointment updateAppointment(Long id, Appointment appointment) {
        Optional<Appointment> existingOpt = appointmentRepository.findById(id);
        
        if (!existingOpt.isPresent()) {
            throw new IllegalArgumentException("预约不存在");
        }
        
        Appointment existing = existingOpt.get();
        
        if (existing.getStatus() == Appointment.Status.COMPLETED || existing.getStatus() == Appointment.Status.CANCELLED) {
            throw new IllegalArgumentException("该预约不能修改");
        }
        
        existing.setGarbageType(appointment.getGarbageType());
        existing.setGarbageDescription(appointment.getGarbageDescription());
        existing.setImage(appointment.getImage());
        existing.setAddress(appointment.getAddress());
        existing.setLatitude(appointment.getLatitude());
        existing.setLongitude(appointment.getLongitude());
        existing.setContactName(appointment.getContactName());
        existing.setContactPhone(appointment.getContactPhone());
        existing.setAppointmentTime(appointment.getAppointmentTime());
        existing.setRemark(appointment.getRemark());
        
        return appointmentRepository.save(existing);
    }
}
