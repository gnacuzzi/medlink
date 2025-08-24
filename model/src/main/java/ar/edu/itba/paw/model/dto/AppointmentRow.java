package ar.edu.itba.paw.model.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for Appointment persistence - contains only IDs and primitive fields
 */
public class AppointmentRow {
    private UUID id;
    private UUID medicId;
    private UUID patientId;
    private UUID officeLocationId;
    private LocalDateTime appointmentAt;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public AppointmentRow() {
    }

    // Constructor with required fields
    public AppointmentRow(UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason) {
        this.medicId = medicId;
        this.patientId = patientId;
        this.appointmentAt = appointmentAt;
        this.reason = reason;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public void setMedicId(UUID medicId) {
        this.medicId = medicId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public UUID getOfficeLocationId() {
        return officeLocationId;
    }

    public void setOfficeLocationId(UUID officeLocationId) {
        this.officeLocationId = officeLocationId;
    }

    public LocalDateTime getAppointmentAt() {
        return appointmentAt;
    }

    public void setAppointmentAt(LocalDateTime appointmentAt) {
        this.appointmentAt = appointmentAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
