package com.directdoc.backend;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// Passes video setup and chat messages between one doctor and one patient.
@Component
public class CallSocketHandler extends TextWebSocketHandler {

    private static class Room {
        WebSocketSession doctor;
        WebSocketSession patient;
        LocalDateTime startedAt;
    }

    private final Map<Long, Room> rooms = new HashMap<>();
    private final JsonMapper json = JsonMapper.builder().build();
    private final DoctorAuthService auth;
    private final AppointmentRepository appointments;
    private final VideoCallRepository calls;

    public CallSocketHandler(DoctorAuthService auth, AppointmentRepository appointments,
                             VideoCallRepository calls) {
        this.auth = auth;
        this.appointments = appointments;
        this.calls = calls;
    }

    // Video setup messages are larger than the default 8 KB limit.
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        session.setTextMessageSizeLimit(64 * 1024);
    }

    @Override
    protected synchronized void handleTextMessage(WebSocketSession session, TextMessage text)
            throws IOException {
        try {
            Map<?, ?> message = json.readValue(text.getPayload(), Map.class);
            String type = String.valueOf(message.get("type"));

            if (type.equals("call")) {
                String doctorId = auth.currentDoctor("Bearer " + message.get("token"))
                        .getReferenceNumber();
                Long id = Long.valueOf(String.valueOf(message.get("appointmentId")));
                enter(session, appointments.findByIdAndDoctorId(id, doctorId).orElseThrow(), true);
            } else if (type.equals("join")) {
                String code = String.valueOf(message.get("joinCode"));
                enter(session, appointments.findByJoinCode(code).orElseThrow(), false);
            } else if (type.equals("end")) {
                leave(session, true); // someone pressed End call
                session.close();
            } else if (Set.of("offer", "answer", "ice", "chat").contains(type)) {
                Room room = rooms.get((Long) session.getAttributes().get("room"));
                if (room == null) return;
                WebSocketSession other = session == room.doctor ? room.patient : room.doctor;
                if (other != null && other.isOpen()) other.sendMessage(text);
            }
        } catch (Exception e) {
            session.close(CloseStatus.POLICY_VIOLATION);
        }
    }

    private void enter(WebSocketSession session, Appointment appointment, boolean isDoctor)
            throws IOException {
        if (!"SCHEDULED".equals(appointment.getStatus())
                || session.getAttributes().containsKey("room")) {
            throw new IllegalStateException("Cannot join");
        }
        Room room = rooms.computeIfAbsent(appointment.getId(), key -> new Room());
        if ((isDoctor ? room.doctor : room.patient) != null) {
            throw new IllegalStateException("Already joined");
        }
        if (isDoctor) room.doctor = session;
        else room.patient = session;
        session.getAttributes().put("room", appointment.getId());

        // Both are here: the doctor's browser now starts the video offer.
        if (room.doctor != null && room.patient != null) {
            room.startedAt = LocalDateTime.now();
            room.doctor.sendMessage(new TextMessage("{\"type\":\"patient-joined\"}"));
        }
    }

    @Override
    public synchronized void afterConnectionClosed(WebSocketSession session, CloseStatus status)
            throws IOException {
        leave(session, false); // lost connection: not completed
    }

    // Ends the call for both sides. Saves first, then tells the other side.
    private void leave(WebSocketSession session, boolean completed) throws IOException {
        Long id = (Long) session.getAttributes().remove("room");
        Room room = id == null ? null : rooms.remove(id);
        if (room == null) return;

        if (room.startedAt != null) {
            Appointment appointment = appointments.findById(id).orElseThrow();
            long seconds = Duration.between(room.startedAt, LocalDateTime.now()).toSeconds();
            calls.save(new VideoCall(appointment, room.startedAt, seconds));
            if (completed) {
                appointment.complete();
                appointments.save(appointment);
            }
        }

        WebSocketSession other = session == room.doctor ? room.patient : room.doctor;
        if (other != null) {
            other.getAttributes().remove("room");
            if (other.isOpen()) other.sendMessage(new TextMessage("{\"type\":\"call-ended\"}"));
        }
    }
}