package com.directdoc.backend;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;

@Service
public class DoctorCredentialService {

    // The plain password is returned once and never saved.
    public record NewLogin(String doctorId, String password) {}

    private final DoctorCredentialRepository credentials;
    private final AdminApplicationService applications;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    public DoctorCredentialService(DoctorCredentialRepository credentials,
                                   AdminApplicationService applications) {
        this.credentials = credentials;
        this.applications = applications;
    }

    // Both steps succeed together, or neither is saved.
    @Transactional
    public NewLogin approve(Long id) {
        applications.decide(id, "APPROVED");
        return createLogin(id);
    }

    // Also replaces the password if the doctor already has a login.
    @Transactional
    public NewLogin createLogin(Long id) {
        AdminDtos.Details doctor = applications.details(id);
        if (!"APPROVED".equals(doctor.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Application is not approved");
        }
        String password = generatePassword(doctor);
        credentials.save(new DoctorCredential(doctor.referenceNumber(), encoder.encode(password)));
        return new NewLogin(doctor.referenceNumber(), password);
    }

    // firstName + 6 random digits + lastName + date of birth (ddMMyyyy)
    private String generatePassword(AdminDtos.Details doctor) {
        String[] parts = doctor.fullName().trim().replaceFirst("(?i)^dr[. ]+", "").split("\\s+");
        String first = clean(parts[0]);
        String last = parts.length > 1 ? clean(parts[parts.length - 1]) : "";
        String digits = String.format("%06d", random.nextInt(1_000_000));
        return (first.isEmpty() ? "Doctor" : first) + digits + last
                + doctor.dateOfBirth().format(DateTimeFormatter.ofPattern("ddMMyyyy"));
    }

    // Letters only, and short enough for BCrypt's length limit.
    private String clean(String name) {
        String letters = name.replaceAll("[^A-Za-z]", "");
        return letters.substring(0, Math.min(letters.length(), 20));
    }
}