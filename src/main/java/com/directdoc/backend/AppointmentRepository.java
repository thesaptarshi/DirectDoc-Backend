package com.directdoc.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorIdOrderByRequestedAtDesc(String doctorId);
    Optional<Appointment> findByIdAndDoctorId(Long id, String doctorId);
    Optional<Appointment> findByJoinCode(String joinCode);
}