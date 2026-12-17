package com.directdoc.backend;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctor-applications")
public class DoctorApplicationController {

    private final DoctorApplicationService service;
    private final DoctorApplicationRepository repository;

    public DoctorApplicationController(DoctorApplicationService service,
                                       DoctorApplicationRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> submit(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String dateOfBirth,
            @RequestParam String address,
            @RequestParam String degree,
            @RequestParam String college,
            @RequestParam Integer graduationYear,
            @RequestParam(required = false) String specialty,
            @RequestParam Integer experience,
            @RequestParam String registrationNumber,
            @RequestParam String council,
            @RequestParam(required = false) String clinicName,
            @RequestParam(required = false) Integer consultationFee,
            @RequestParam MultipartFile photo,
            @RequestParam MultipartFile degreeCertificate,
            @RequestParam MultipartFile registrationCertificate,
            @RequestParam(required = false) MultipartFile specializationCertificate,
            @RequestParam(required = false) MultipartFile identityDocument) {

        try {
            DoctorApplication app = new DoctorApplication();
            app.setFullName(fullName.trim());
            app.setEmail(email.trim().toLowerCase());
            app.setPhone(phone.trim());
            app.setDateOfBirth(LocalDate.parse(dateOfBirth));
            app.setAddress(address.trim());
            app.setDegree(degree);
            app.setCollege(college.trim());
            app.setGraduationYear(graduationYear);
            app.setSpecialty(specialty == null || specialty.isBlank() ? null : specialty.trim());
            app.setExperience(experience);
            app.setRegistrationNumber(registrationNumber.trim());
            app.setCouncil(council.trim());
            app.setClinicName(clinicName == null || clinicName.isBlank() ? null : clinicName.trim());
            app.setConsultationFee(consultationFee);

            DoctorApplicationService.validate(app);

            DoctorApplication saved = service.submit(
                    app, photo, degreeCertificate, registrationCertificate,
                    specializationCertificate, identityDocument);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "referenceNumber", saved.getReferenceNumber(),
                    "status", saved.getStatus()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        } catch (IllegalArgumentException | java.time.format.DateTimeParseException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Could not save the application. Please try again."));
        }
    }

    // Handy for checking that data is really in the database
    @GetMapping
    public List<DoctorApplication> all() {
        return repository.findAll();
    }
}