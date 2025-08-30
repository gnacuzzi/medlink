package ar.edu.itba.paw.model.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for Patient persistence - contains only IDs and primitive fields
 */
public class PatientRow {
    private UUID id;
    private UUID userId;
    private String coverageName;
    private String coveragePlan;
    private String affiliateNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public PatientRow() {
    }

    // Constructor with required fields
    public PatientRow(UUID userId, String coverageName, String coveragePlan, String affiliateNumber) {
        this.userId = userId;
        this.coverageName = coverageName;
        this.coveragePlan = coveragePlan;
        this.affiliateNumber = affiliateNumber;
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

    public String getCoverageName() {
        return coverageName;
    }

    public void setCoverageName(String coverageName) {
        this.coverageName = coverageName;
    }

    public String getCoveragePlan() {
        return coveragePlan;
    }

    public void setCoveragePlan(String coveragePlan) {
        this.coveragePlan = coveragePlan;
    }

    public String getAffiliateNumber() {
        return affiliateNumber;
    }

    public void setAffiliateNumber(String affiliateNumber) {
        this.affiliateNumber = affiliateNumber;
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
