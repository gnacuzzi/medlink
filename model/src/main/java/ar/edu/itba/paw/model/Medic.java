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
    
    // Campos de oficina
    private String name;
    private String address;
    private String city;
    private String postalCode;
    private String country;
    private java.time.LocalTime appointmentDuration; // Duración de cada turno
    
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

    // Getters y setters para campos de oficina
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public java.time.LocalTime getAppointmentDuration() {
        return appointmentDuration;
    }

    public void setAppointmentDuration(java.time.LocalTime appointmentDuration) {
        this.appointmentDuration = appointmentDuration;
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
