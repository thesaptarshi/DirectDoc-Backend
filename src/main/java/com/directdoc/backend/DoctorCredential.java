package com.directdoc.backend;

import jakarta.persistence.*;

@Entity
@Table(name = "doctor_credentials")
public class DoctorCredential {

    @Id
    @Column(name = "doctor_id", length = 20)
    private String doctorId; // same value as the application's reference number

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword = true;

    protected DoctorCredential() {}

    public DoctorCredential(String doctorId, String passwordHash) {
        this.doctorId = doctorId;
        this.passwordHash = passwordHash;
    }

    public String getDoctorId() { return doctorId; }
    public String getPasswordHash() { return passwordHash; }
}