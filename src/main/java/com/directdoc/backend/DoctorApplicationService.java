package com.directdoc.backend;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class DoctorApplicationService {

    private final DoctorApplicationRepository repository;
    private final FileStorageService storage;

    public DoctorApplicationService(DoctorApplicationRepository repository, FileStorageService storage) {
        this.repository = repository;
        this.storage = storage;
    }

    @Transactional
    public DoctorApplication submit(
            DoctorApplication app,
            MultipartFile photo,
            MultipartFile degreeCertificate,
            MultipartFile registrationCertificate,
            MultipartFile specializationCertificate,
            MultipartFile identityDocument) throws IOException {

        if (repository.existsByEmail(app.getEmail())) {
            throw new IllegalStateException("An application with this email already exists.");
        }
        if (repository.existsByRegistrationNumber(app.getRegistrationNumber())) {
            throw new IllegalStateException("An application with this registration number already exists.");
        }

        app.setPhotoPath(storage.save(photo, "photo"));
        app.setDegreeCertificatePath(storage.save(degreeCertificate, "degree"));
        app.setRegistrationCertificatePath(storage.save(registrationCertificate, "registration"));
        app.setSpecializationCertificatePath(storage.save(specializationCertificate, "specialization"));
        app.setIdentityDocumentPath(storage.save(identityDocument, "identity"));

        app.setReferenceNumber(generateReference());
        app.setStatus("PENDING_VERIFICATION");

        return repository.save(app);
    }

    private String generateReference() {
        var ref = new Object() {
            String ref;
        };
        do {
            ref.ref = "DOC-" + (10_000_000 + ThreadLocalRandom.current().nextInt(90_000_000));
        } while (repository.findAll().stream().anyMatch(a -> a.getReferenceNumber().equals(ref.ref)));
        return ref.ref;
    }

    public static void validate(DoctorApplication a) {
        if (!a.getEmail().matches("^\\S+@\\S+\\.\\S+$"))
            throw new IllegalArgumentException("Enter a valid email address.");
        if (!a.getPhone().matches("^[6-9]\\d{9}$"))
            throw new IllegalArgumentException("Enter a valid 10-digit Indian mobile number.");
        if (!a.getDateOfBirth().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Enter a valid date of birth.");
        if (a.getGraduationYear() < 1950 || a.getGraduationYear() > LocalDate.now().getYear())
            throw new IllegalArgumentException("Enter a valid graduation year.");
        if (a.getExperience() < 0 || a.getExperience() > 70)
            throw new IllegalArgumentException("Enter valid years of experience.");
    }
}