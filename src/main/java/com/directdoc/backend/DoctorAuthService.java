package com.directdoc.backend;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Simple login sessions kept in memory. Restarting the server logs doctors out.
@Service
public class DoctorAuthService {

    private record Session(String doctorId, String passwordHash, Instant expires) {}
    private record Failures(int count, Instant since) {}

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final Map<String, Failures> failures = new ConcurrentHashMap<>();
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private final DoctorCredentialRepository credentials;
    private final AdminApplicationRepository applications;

    public DoctorAuthService(DoctorCredentialRepository credentials,
                             AdminApplicationRepository applications) {
        this.credentials = credentials;
        this.applications = applications;
    }

    public String login(String doctorId, String password) {
        if (doctorId == null || password == null || password.length() > 72) throw wrongLogin();
        String id = doctorId.trim().toUpperCase();
        DoctorCredential credential = credentials.findById(id).orElseThrow(this::wrongLogin);

        // 5 wrong passwords block this account for 15 minutes.
        Failures past = failures.get(id);
        boolean recent = past != null && past.since().plusSeconds(900).isAfter(Instant.now());
        if (recent && past.count() >= 5) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Try again later");
        }

        if (!encoder.matches(password, credential.getPasswordHash())) {
            failures.put(id, recent
                    ? new Failures(past.count() + 1, past.since())
                    : new Failures(1, Instant.now()));
            throw wrongLogin();
        }

        failures.remove(id);
        String token = UUID.randomUUID().toString();
        sessions.put(token, new Session(id, credential.getPasswordHash(),
                Instant.now().plusSeconds(3600)));
        return token;
    }

    // Returns the application of the logged-in doctor only.
    public DoctorApplication currentDoctor(String header) {
        String token = header == null ? "" : header.replaceFirst("^Bearer ", "");
        Session session = sessions.get(token);
        if (session == null || session.expires().isBefore(Instant.now())) throw loggedOut();

        // A password reset ends old sessions.
        boolean samePassword = credentials.findById(session.doctorId())
                .map(c -> c.getPasswordHash().equals(session.passwordHash()))
                .orElse(false);
        if (!samePassword) throw loggedOut();

        return applications.findByReferenceNumber(session.doctorId())
                .filter(a -> "APPROVED".equals(a.getStatus()))
                .orElseThrow(this::loggedOut);
    }

    private ResponseStatusException wrongLogin() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong Doctor ID or password");
    }

    private ResponseStatusException loggedOut() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again");
    }
}