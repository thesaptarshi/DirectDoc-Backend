package com.directdoc.backend;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "video_calls")
public class VideoCall {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    private LocalDateTime startedAt;
    private long durationSeconds;

    protected VideoCall() {}

    public VideoCall(Appointment appointment, LocalDateTime startedAt, long durationSeconds) {
        this.appointment = appointment;
        this.startedAt = startedAt;
        this.durationSeconds = durationSeconds;
    }

    public Long getId() { return id; }
    public Appointment getAppointment() { return appointment; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public long getDurationSeconds() { return durationSeconds; }
}