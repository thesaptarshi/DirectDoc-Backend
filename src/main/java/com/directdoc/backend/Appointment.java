package com.directdoc.backend;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String doctorId;
    private String patientName;
    private String patientEmail;
    private String patientPhone;
    private String reason;
    private LocalDateTime requestedAt;
    private String status;
    private LocalDateTime scheduledAt;
    private String joinCode; // the patient uses this to join the call

    protected Appointment() {}

    // A new request from a patient.
    public Appointment(String doctorId, String patientName, String patientEmail,
                       String patientPhone, String reason, String joinCode) {
        this.doctorId = doctorId;
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.patientPhone = patientPhone;
        this.reason = reason;
        this.joinCode = joinCode;
        this.requestedAt = LocalDateTime.now();
        this.status = "REQUESTED";
    }

    public Long getId() { return id; }
    public String getDoctorId() { return doctorId; }
    public String getPatientName() { return patientName; }
    public String getPatientPhone() { return patientPhone; }
    public void complete() { this.status = "COMPLETED"; }
    public String getReason() { return reason; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public String getStatus() { return status; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }

    public void schedule(LocalDateTime time) {
        this.scheduledAt = time;
        this.status = "SCHEDULED";
    }
}