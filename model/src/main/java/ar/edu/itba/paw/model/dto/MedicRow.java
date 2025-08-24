package ar.edu.itba.paw.model.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for Medic persistence - contains only IDs and primitive fields
 */
public class MedicRow {
    private UUID id;
    private UUID userId;
    private String licenseNumber;
    private String specialty;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public MedicRow() {
    }

    // Constructor with required fields
    public MedicRow(UUID userId, String licenseNumber, String specialty) {
        this.userId = userId;
        this.licenseNumber = licenseNumber;
        this.specialty = specialty;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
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
