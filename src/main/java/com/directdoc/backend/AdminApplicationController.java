package com.directdoc.backend;

import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
 //@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:3000"})
public class AdminApplicationController {

    private final AdminApplicationService service;
    private final DoctorCredentialService logins;

    public AdminApplicationController(AdminApplicationService service,
                                      DoctorCredentialService logins) {
        this.service = service;
        this.logins = logins;
    }

    @GetMapping("/stats")
    public AdminDtos.Stats stats() {
        return service.stats();
    }

    // Optional: ?status=PENDING_VERIFICATION, APPROVED or REJECTED
    @GetMapping("/applications")
    public List<AdminDtos.Summary> list(@RequestParam(name = "status", required = false) String status) {
        return service.list(status);
    }

    @GetMapping("/applications/recent")
    public List<AdminDtos.Summary> recent() {
        return service.recent();
    }

    @GetMapping("/applications/{id}")
    public AdminDtos.Details details(@PathVariable("id") Long id) {
        return service.details(id);
    }

    @PostMapping("/applications/{id}/approve")
    public DoctorCredentialService.NewLogin approve(@PathVariable("id") Long id) {
        return logins.approve(id);
    }

    @PostMapping("/applications/{id}/credentials")
    public DoctorCredentialService.NewLogin credentials(@PathVariable("id") Long id) {
        return logins.createLogin(id);
    }

    @PostMapping("/applications/{id}/reject")
    public AdminDtos.Details reject(@PathVariable("id") Long id) {
        return service.decide(id, "REJECTED");
    }

    @GetMapping("/applications/{id}/documents/{type}")
    public ResponseEntity<Resource> document(@PathVariable("id") Long id,
                                             @PathVariable("type") String type) {
        Resource file = service.document(id, type);
        MediaType mediaType = MediaTypeFactory.getMediaType(file)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header("X-Content-Type-Options", "nosniff")
                .body(file);
    }
}