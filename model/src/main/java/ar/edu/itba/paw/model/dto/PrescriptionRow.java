package ar.edu.itba.paw.model.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for Prescription persistence - contains only IDs and primitive fields
 */
public class PrescriptionRow {
    private UUID id;
    private UUID patientId;
    private UUID medicId;
    private UUID appointmentId;
    private String frequency;
    private String description;
    private byte[] prescriptionFile;
    private boolean isBought;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public PrescriptionRow() {
    }

    // Constructor with required fields
    public PrescriptionRow(UUID patientId, UUID medicId, UUID appointmentId, String frequency, String description,
            byte[] prescriptionFile) {
        this.patientId = patientId;
        this.medicId = medicId;
        this.appointmentId = appointmentId;
        this.frequency = frequency;
        this.description = description;
        this.prescriptionFile = prescriptionFile;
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

    public UUID getMedicId() {
        return medicId;
    }

    public void setMedicId(UUID medicId) {
        this.medicId = medicId;
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(UUID appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public byte[] getPrescriptionFile() {
        return prescriptionFile;
    }

    public void setPrescriptionFile(byte[] prescriptionFile) {
        this.prescriptionFile = prescriptionFile;
    }

    public boolean isBought() {
        return isBought;
    }

    public void setBought(boolean bought) {
        isBought = bought;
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
