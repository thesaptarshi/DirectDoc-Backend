package com.directdoc.backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminApplicationService {

    private final AdminApplicationRepository repository;
    private final Path uploadDir;

    public AdminApplicationService(AdminApplicationRepository repository,
                                   @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.repository = repository;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public AdminDtos.Stats stats() {
        return new AdminDtos.Stats(
                repository.count(),
                repository.countByStatus("PENDING_VERIFICATION"),
                repository.countByStatus("APPROVED"),
                repository.countByStatus("REJECTED"));
    }

    public List<AdminDtos.Summary> list(String status) {
        List<DoctorApplication> rows = (status == null || status.isBlank())
                ? repository.findAllByOrderByCreatedAtDesc()
                : repository.findByStatusOrderByCreatedAtDesc(status);
        return rows.stream().map(this::toSummary).toList();
    }

    public List<AdminDtos.Summary> recent() {
        return repository.findTop5ByOrderByCreatedAtDesc().stream().map(this::toSummary).toList();
    }

    public AdminDtos.Details details(Long id) {
        DoctorApplication a = find(id);
        List<String> documents = documentPaths(a).entrySet().stream()
                .filter(e -> e.getValue() != null)
                .map(Map.Entry::getKey)
                .toList();
        return new AdminDtos.Details(a.getId(), a.getReferenceNumber(), a.getStatus(),
                a.getCreatedAt(), a.getFullName(), a.getEmail(), a.getPhone(),
                a.getDateOfBirth(), a.getAddress(), a.getDegree(), a.getCollege(),
                a.getGraduationYear(), a.getSpecialty(), a.getExperience(),
                a.getRegistrationNumber(), a.getCouncil(), a.getClinicName(),
                a.getConsultationFee(), documents);
    }

    // Only a pending application can be approved or rejected.
    @Transactional
    public AdminDtos.Details decide(Long id, String newStatus) {
        DoctorApplication a = find(id);
        if (!"PENDING_VERIFICATION".equals(a.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Application is already decided");
        }
        a.setStatus(newStatus);
        return details(id);
    }

    public Resource document(Long id, String type) {
        String stored = documentPaths(find(id)).get(type);
        if (stored == null) throw notFound("Document not found");

        // Works for a stored file name, "uploads/name", or a full path.
        Path path = Paths.get(stored);
        if (!path.isAbsolute()) {
            path = path.startsWith(uploadDir.getFileName())
                    ? uploadDir.resolveSibling(path)
                    : uploadDir.resolve(path);
        }
        path = path.toAbsolutePath().normalize();

        // Never serve anything outside the upload folder.
        if (!path.startsWith(uploadDir) || !Files.isRegularFile(path)) {
            throw notFound("File is missing from the upload folder");
        }
        return new FileSystemResource(path);
    }

    private Map<String, String> documentPaths(DoctorApplication a) {
        Map<String, String> paths = new LinkedHashMap<>();
        paths.put("photo", a.getPhotoPath());
        paths.put("degree", a.getDegreeCertificatePath());
        paths.put("registration", a.getRegistrationCertificatePath());
        paths.put("specialization", a.getSpecializationCertificatePath());
        paths.put("identity", a.getIdentityDocumentPath());
        return paths;
    }

    private DoctorApplication find(Long id) {
        return repository.findById(id).orElseThrow(() -> notFound("Application not found"));
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private AdminDtos.Summary toSummary(DoctorApplication a) {
        return new AdminDtos.Summary(a.getId(), a.getReferenceNumber(), a.getFullName(),
                a.getEmail(), a.getSpecialty(), a.getStatus(), a.getCreatedAt());
    }
}