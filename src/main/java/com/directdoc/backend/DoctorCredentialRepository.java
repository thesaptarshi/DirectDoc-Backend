package com.directdoc.backend;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorCredentialRepository extends JpaRepository<DoctorCredential, String> {
}