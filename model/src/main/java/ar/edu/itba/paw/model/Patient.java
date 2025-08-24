package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Model representing a patient entity
 */
public class Patient {
    private UUID id;
    private User user;
    private String coverageName;
    private String coveragePlan;
    private String afiliateNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public Patient() {
    }

    // Constructor with required fields
    public Patient(User user, String coverageName, String coveragePlan, String afiliateNumber) {
        this.user = user;
        this.coverageName = coverageName;
        this.coveragePlan = coveragePlan;
        this.afiliateNumber = afiliateNumber;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
