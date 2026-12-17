package com.directdoc.backend;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "doctor_applications",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "email"),
                @UniqueConstraint(columnNames = "registration_number")
        }
)
public class DoctorApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_number", nullable = false, unique = true, length = 20)
    private String referenceNumber;

    // Personal information
    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false, length = 15)
    private String phone;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false, length = 500)
    private String address;

    // Medical qualifications
    @Column(nullable = false, length = 20)
    private String degree;

    @Column(nullable = false)
    private String college;

    @Column(name = "graduation_year", nullable = false)
    private Integer graduationYear;

    private String specialty;

    @Column(nullable = false)
    private Integer experience;

    // Registration
    @Column(name = "registration_number", nullable = false)
    private String registrationNumber;

    @Column(nullable = false)
    private String council;

    // Practice details
    @Column(name = "clinic_name")
    private String clinicName;

    @Column(name = "consultation_fee")
    private Integer consultationFee;

    // Uploaded file paths
    @Column(name = "photo_path")
    private String photoPath;

    @Column(name = "degree_certificate_path")
    private String degreeCertificatePath;

    @Column(name = "registration_certificate_path")
    private String registrationCertificatePath;

    @Column(name = "specialization_certificate_path")
    private String specializationCertificatePath;

    @Column(name = "identity_document_path")
    private String identityDocumentPath;

    // Workflow
    @Column(nullable = false, length = 30)
    private String status = "PENDING_VERIFICATION";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ---------- Getters and setters ----------
    public Long getId() { return id; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }

    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public Integer getExperience() { return experience; }
    public void setExperience(Integer experience) { this.experience = experience; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public String getCouncil() { return council; }
    public void setCouncil(String council) { this.council = council; }

    public String getClinicName() { return clinicName; }
    public void setClinicName(String clinicName) { this.clinicName = clinicName; }

    public Integer getConsultationFee() { return consultationFee; }
    public void setConsultationFee(Integer consultationFee) { this.consultationFee = consultationFee; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }

    public String getDegreeCertificatePath() { return degreeCertificatePath; }
    public void setDegreeCertificatePath(String p) { this.degreeCertificatePath = p; }

    public String getRegistrationCertificatePath() { return registrationCertificatePath; }
    public void setRegistrationCertificatePath(String p) { this.registrationCertificatePath = p; }

    public String getSpecializationCertificatePath() { return specializationCertificatePath; }
    public void setSpecializationCertificatePath(String p) { this.specializationCertificatePath = p; }

    public String getIdentityDocumentPath() { return identityDocumentPath; }
    public void setIdentityDocumentPath(String p) { this.identityDocumentPath = p; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}