package com.directdoc.backend;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/doctor")
//@CrossOrigin(origins = "http://localhost:5175")
public class AppointmentController {

    public record Item(Long id, String patientName, String patientPhone, String reason, LocalDateTime requestedAt,
                       String status, LocalDateTime scheduledAt) {}
    public record ScheduleRequest(LocalDateTime scheduledAt) {}
    public record CallItem(Long id, String patientName, String patientPhone,
                           LocalDateTime startedAt,
                           long durationSeconds) {}

    private final DoctorAuthService auth;
    private final AppointmentRepository appointments;
    private final VideoCallRepository calls;

    public AppointmentController(DoctorAuthService auth, AppointmentRepository appointments,
                                 VideoCallRepository calls) {
        this.auth = auth;
        this.appointments = appointments;
        this.calls = calls;
    }

    @GetMapping("/appointments")
    public List<Item> list(@RequestHeader(value = "Authorization", required = false) String header) {
        return appointments.findByDoctorIdOrderByRequestedAtDesc(doctorId(header)).stream()
                .filter(a -> !"COMPLETED".equals(a.getStatus()))
                .map(a -> new Item(a.getId(), a.getPatientName(), a.getPatientPhone(), a.getReason(),
                        a.getRequestedAt(), a.getStatus(), a.getScheduledAt()))
                .toList();
    }

    @PostMapping("/appointments/{id}/schedule")
    public void schedule(@RequestHeader(value = "Authorization", required = false) String header,
                         @PathVariable("id") Long id,
                         @RequestBody ScheduleRequest request) {
        // A doctor can only change their own appointments.
        Appointment appointment = appointments.findByIdAndDoctorId(id, doctorId(header))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (request.scheduledAt() == null || !request.scheduledAt().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a future time");
        }
        if ("COMPLETED".equals(appointment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already completed");
        }
        appointment.schedule(request.scheduledAt());
        appointments.save(appointment);
    }

    @GetMapping("/history")
    public List<CallItem> history(
            @RequestHeader(value = "Authorization", required = false) String header) {
        return calls.findByAppointment_DoctorIdOrderByStartedAtDesc(doctorId(header)).stream()
                .filter(c -> "COMPLETED".equals(c.getAppointment().getStatus()))
                .map(c -> new CallItem(c.getId(), c.getAppointment().getPatientName(),
                        c.getAppointment().getPatientPhone(),
                        c.getStartedAt(), c.getDurationSeconds()))
                .toList();
    }

    private String doctorId(String header) {
        return auth.currentDoctor(header).getReferenceNumber();
    }
}