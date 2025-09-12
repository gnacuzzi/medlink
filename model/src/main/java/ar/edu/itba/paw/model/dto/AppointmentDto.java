package ar.edu.itba.paw.model.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class AppointmentDto {
    private UUID id;
    private MedicDto medic;
    private PatientDto patient;
    private LocalDateTime appointmentAt;
    private String reason;

    public AppointmentDto(UUID id, LocalDateTime appointmentAt, String reason, MedicDto medic, PatientDto patient) {
        this.id = id;
        this.appointmentAt = appointmentAt;
        this.reason = reason;
        this.medic = medic;
        this.patient = patient;
    }

    public UUID getId() {
        return id;
    }

    public LocalDateTime getAppointmentAt() {
        return appointmentAt;
    }

    public String getReason() {
        return reason;
    }

    public MedicDto getMedic() {
        return medic;
    }

    public PatientDto getPatient() {
        return patient;
    }
}
