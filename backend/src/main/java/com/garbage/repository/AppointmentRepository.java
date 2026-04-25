package com.garbage.repository;

import com.garbage.entity.Appointment;
import com.garbage.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Appointment> findByAssignedWorkerOrderByCreatedAtDesc(User worker);
    List<Appointment> findByStatusOrderByCreatedAtDesc(Appointment.Status status);
    List<Appointment> findByAssignedWorkerIsNullOrderByCreatedAtDesc();
}
