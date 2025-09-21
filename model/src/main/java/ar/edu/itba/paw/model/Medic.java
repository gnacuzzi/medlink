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
    private String address;
    private String city;
    private String postalCode;
    private String country;
    private String appointmentDuration;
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
    
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getAppointmentDuration() {
        return appointmentDuration;
    }

    public void setAppointmentDuration(String appointmentDuration) {
        this.appointmentDuration = appointmentDuration;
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

    // Delegate methods to User for consistency
    public String getFirstName() {
        return user != null ? user.getFirstName() : null;
    }

    public String getLastName() {
        return user != null ? user.getLastName() : null;
    }

    public String getEmail() {
        return user != null ? user.getEmail() : null;
    }

    public String getMobile() {
        return user != null ? user.getMobile() : null;
    }

    public String getIdNumber() {
        return user != null ? user.getIdNumber() : null;
    }

    public java.time.LocalDate getDateOfBirth() {
        return user != null ? user.getDateOfBirth() : null;
    }

    public Integer getAge() {
        if (user == null || user.getDateOfBirth() == null) {
            return null;
        }
        return java.time.Period.between(user.getDateOfBirth(), java.time.LocalDate.now()).getYears();
    }
}
