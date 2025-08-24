package ar.edu.itba.paw.model.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for PreviousExam persistence operations
 */
public class PreviousExamRow {
    private UUID id;
    private UUID patientId;
    private String type;
    private String description;
    private byte[] file;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public PreviousExamRow() {
    }

    // Constructor with required fields
    public PreviousExamRow(UUID patientId, String type, String description, byte[] file) {
        this.patientId = patientId;
        this.type = type;
        this.description = description;
        this.file = file;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public byte[] getFile() {
        return file;
    }

    public void setFile(byte[] file) {
        this.file = file;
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
