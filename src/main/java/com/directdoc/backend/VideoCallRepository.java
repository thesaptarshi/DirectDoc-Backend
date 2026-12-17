package com.directdoc.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VideoCallRepository extends JpaRepository<VideoCall, Long> {
    List<VideoCall> findByAppointment_DoctorIdOrderByStartedAtDesc(String doctorId);
}