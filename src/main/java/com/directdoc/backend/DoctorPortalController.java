package com.directdoc.backend;

import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctor")
//@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174",
        //"http://localhost:5175", "http://localhost:3000"})
public class DoctorPortalController {

    public record LoginRequest(String doctorId, String password) {}
    public record LoginResponse(String token) {}

    private final DoctorAuthService auth;
    private final AdminApplicationService applications;

    public DoctorPortalController(DoctorAuthService auth, AdminApplicationService applications) {
        this.auth = auth;
        this.applications = applications;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return new LoginResponse(auth.login(request.doctorId(), request.password()));
    }

    @GetMapping("/me")
    public AdminDtos.Details me(
            @RequestHeader(value = "Authorization", required = false) String header) {
        return applications.details(auth.currentDoctor(header).getId());
    }

    @GetMapping("/me/photo")
    public ResponseEntity<Resource> photo(
            @RequestHeader(value = "Authorization", required = false) String header) {
        Resource file = applications.document(auth.currentDoctor(header).getId(), "photo");
        return ResponseEntity.ok()
                .contentType(MediaTypeFactory.getMediaType(file)
                        .orElse(MediaType.APPLICATION_OCTET_STREAM))
                .body(file);
    }
}