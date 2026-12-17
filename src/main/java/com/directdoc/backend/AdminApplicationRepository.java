package com.directdoc.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Read queries for the admin portal. Uses the same doctor_applications table.
public interface AdminApplicationRepository extends JpaRepository<DoctorApplication, Long> {
    List<DoctorApplication> findAllByOrderByCreatedAtDesc();
    List<DoctorApplication> findByStatusOrderByCreatedAtDesc(String status);
    List<DoctorApplication> findTop5ByOrderByCreatedAtDesc();
    long countByStatus(String status);
    java.util.Optional<DoctorApplication> findByReferenceNumber(String referenceNumber);
}