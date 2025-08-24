package ar.edu.itba.paw.model.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for Exam persistence - contains only IDs and primitive fields
 */
public class ExamRow {
    private UUID id;
    private UUID appointmentId;
    private UUID patientId;
    private UUID medicId;
    private String description;
    private String type;
    private byte[] orderFile;
    private byte[] resultFile;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public ExamRow() {
    }

    // Constructor with required fields
    public ExamRow(UUID appointmentId, UUID patientId, UUID medicId, String description, String type,
            byte[] orderFile) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.medicId = medicId;
        this.description = description;
        this.type = type;
        this.orderFile = orderFile;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(UUID appointmentId) {
        this.appointmentId = appointmentId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public void setMedicId(UUID medicId) {
        this.medicId = medicId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public byte[] getOrderFile() {
        return orderFile;
    }

    public void setOrderFile(byte[] orderFile) {
        this.orderFile = orderFile;
    }

    public byte[] getResultFile() {
        return resultFile;
    }

    public void setResultFile(byte[] resultFile) {
        this.resultFile = resultFile;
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
