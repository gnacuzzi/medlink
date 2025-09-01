package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Model representing a medic entity
 */
public class Medic {
    private UUID id;
    private User user;
    private String licenseNumber;
    private String specialty;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public Medic() {
    }

    public Medic(UUID id) {
        this.id = id;
    }

    // Constructor with required fields
    public Medic(User user, String licenseNumber, String specialty) {
        this.user = user;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
