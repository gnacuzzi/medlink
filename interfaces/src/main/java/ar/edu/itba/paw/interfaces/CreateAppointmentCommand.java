package ar.edu.itba.paw.interfaces;

import java.time.LocalDateTime;
import java.util.UUID;

public final class CreateAppointmentCommand {

    private final UUID medicId;
    private final UUID patientId;
    private final LocalDateTime appointmentAt;
    private final String reason;

    public CreateAppointmentCommand(final UUID medicId,
                                    final UUID patientId,
                                    final LocalDateTime appointmentAt,
                                    final String reason) {
        this.medicId = medicId;
        this.patientId = patientId;
        this.appointmentAt = appointmentAt;
        this.reason = reason;
    }

    public UUID getMedicId() { return medicId; }
    public UUID getPatientId() { return patientId; }
    public LocalDateTime getAppointmentAt() { return appointmentAt; }
    public String getReason() { return reason; }
}
