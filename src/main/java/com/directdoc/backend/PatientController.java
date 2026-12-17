package com.directdoc.backend;

import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/patient")
//@CrossOrigin(origins = "http://localhost:5176")
public class PatientController {

    public record Doctor(String doctorId, String fullName, String specialty, Integer experience,
                         String clinicName, Integer consultationFee, String photoUrl) {}
    public record NewAppointment(String doctorId, String patientName,
                                 String patientEmail, String patientPhone,
                                 String reason) {}
    public record Created(String joinCode) {}
    public record Status(String doctorName, String status, LocalDateTime scheduledAt) {}

    private final DoctorCredentialRepository credentials;
    private final AdminApplicationRepository applications;
    private final AdminApplicationService files;
    private final AppointmentRepository appointments;

    public PatientController(DoctorCredentialRepository credentials,
                             AdminApplicationRepository applications,
                             AdminApplicationService files,
                             AppointmentRepository appointments) {
        this.credentials = credentials;
        this.applications = applications;
        this.files = files;
        this.appointments = appointments;
    }

    // Only approved doctors who have a login. No private details are sent.
    @GetMapping("/doctors")
    public List<Doctor> doctors() {
        return credentials.findAll().stream()
                .map(c -> applications.findByReferenceNumber(c.getDoctorId()).orElse(null))
                .filter(a -> a != null && "APPROVED".equals(a.getStatus()))
                .map(a -> new Doctor(a.getReferenceNumber(), a.getFullName(),
                        a.getSpecialty() == null || a.getSpecialty().isBlank()
                                ? "General" : a.getSpecialty(),
                        a.getExperience(), a.getClinicName(), a.getConsultationFee(),
                        "/api/patient/doctors/" + a.getReferenceNumber() + "/photo"))
                .toList();
    }

    @GetMapping("/doctors/{doctorId}/photo")
    public ResponseEntity<Resource> photo(@PathVariable("doctorId") String doctorId) {
        Resource file = files.document(approved(doctorId).getId(), "photo");
        return ResponseEntity.ok()
                .contentType(MediaTypeFactory.getMediaType(file)
                        .orElse(MediaType.APPLICATION_OCTET_STREAM))
                .body(file);
    }

    @PostMapping("/appointments")
    public Created create(@RequestBody NewAppointment request) {
        require(request.patientName(), 255);
        require(request.patientEmail(), 255);
        require(request.reason(), 500);
        if (request.patientPhone() == null || !request.patientPhone().matches("[6-9][0-9]{9}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid phone number");
        }
        String doctorId = approved(request.doctorId()).getReferenceNumber();

        String joinCode = "DD-" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 12).toUpperCase();
        appointments.save(new Appointment(doctorId, request.patientName().trim(),
                request.patientEmail().trim(), request.patientPhone(),
                request.reason().trim(), joinCode));
        return new Created(joinCode);
    }

    @GetMapping("/appointments/{joinCode}")
    public Status status(@PathVariable("joinCode") String joinCode) {
        Appointment appointment = appointments.findByJoinCode(joinCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String doctorName = applications.findByReferenceNumber(appointment.getDoctorId())
                .map(DoctorApplication::getFullName).orElse("Doctor");
        return new Status(doctorName, appointment.getStatus(), appointment.getScheduledAt());
    }

    private DoctorApplication approved(String doctorId) {
        if (doctorId == null || !credentials.existsById(doctorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");
        }
        return applications.findByReferenceNumber(doctorId)
                .filter(a -> "APPROVED".equals(a.getStatus()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void require(String value, int max) {
        if (value == null || value.isBlank() || value.length() > max) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check the form fields");
        }
    }
}