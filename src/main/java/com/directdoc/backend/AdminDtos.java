package com.directdoc.backend;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Data sent to the admin portal. Server file paths are never included.
public final class AdminDtos {
    private AdminDtos() {}

    public record Stats(long total, long pending, long approved, long rejected) {}

    public record Summary(Long id, String referenceNumber, String fullName, String email,
                          String specialty, String status, LocalDateTime createdAt) {}

    public record Details(Long id, String referenceNumber, String status, LocalDateTime createdAt,
                          String fullName, String email, String phone, LocalDate dateOfBirth,
                          String address, String degree, String college, Integer graduationYear,
                          String specialty, Integer experience, String registrationNumber,
                          String council, String clinicName, Integer consultationFee,
                          List<String> documents) {}
}