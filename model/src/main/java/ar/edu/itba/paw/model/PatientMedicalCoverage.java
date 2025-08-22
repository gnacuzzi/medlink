package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Model representing a patient's medical coverage information
 */
public class PatientMedicalCoverage {
    private UUID id;
    private String name;
    private String plan;
    private String afiliateNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public PatientMedicalCoverage() {
    }

    // Constructor with required fields
    public PatientMedicalCoverage(String name, String plan, String afiliateNumber) {
        this.name = name;
        this.plan = plan;
        this.afiliateNumber = afiliateNumber;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public String getAfiliateNumber() {
        return afiliateNumber;
    }

    public void setAfiliateNumber(String afiliateNumber) {
        this.afiliateNumber = afiliateNumber;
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
