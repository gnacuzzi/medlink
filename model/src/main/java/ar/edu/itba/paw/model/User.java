package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class User {
    private UUID id;
    private String idNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String mobile;
    private String passwordHash;
    private UserRole role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Relationships
    private MedicInfo medicInfo;
    private PatientMedicalCoverage patientCoverage;

    // Default constructor
    public User() {
    }

    // Constructor with required fields
    public User(String idNumber, String firstName, String lastName, String email,
            String mobile, String passwordHash, UserRole role) {
        this.idNumber = idNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.mobile = mobile;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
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

    public MedicInfo getMedicInfo() {
        return medicInfo;
    }

    public void setMedicInfo(MedicInfo medicInfo) {
        this.medicInfo = medicInfo;
    }

    public PatientMedicalCoverage getPatientCoverage() {
        return patientCoverage;
    }

    public void setPatientCoverage(PatientMedicalCoverage patientCoverage) {
        this.patientCoverage = patientCoverage;
    }
}
