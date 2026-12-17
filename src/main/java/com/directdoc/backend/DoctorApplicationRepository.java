package com.directdoc.backend;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorApplicationRepository extends JpaRepository<DoctorApplication, Long> {
    boolean existsByEmail(String email);
    boolean existsByRegistrationNumber(String registrationNumber);
}