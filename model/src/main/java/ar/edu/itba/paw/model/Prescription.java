package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Model representing a medical prescription
 */
public class Prescription {
    private UUID id;
    private Appointment appointment;
    private Patient patient;
    private Medic medic;
    private String frequency;
    private String description;
    private List<File> prescriptionFiles;
    private boolean isBought;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public Prescription() {
    }

    // Constructor with required fields
    public Prescription(Appointment appointment, String frequency, String description, List<File> prescriptionFiles) {
        this.appointment = appointment;
        this.frequency = frequency;
        this.description = description;
        this.prescriptionFiles = prescriptionFiles;
    }

    // Constructor with all fields
    public Prescription(Patient patient, Medic medic, Appointment appointment, String frequency, String description,
            List<File> prescriptionFiles) {
        this.patient = patient;
        this.medic = medic;
        this.appointment = appointment;
        this.frequency = frequency;
        this.description = description;
        this.prescriptionFiles = prescriptionFiles;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Medic getMedic() {
        return medic;
    }

    public void setMedic(Medic medic) {
        this.medic = medic;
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

    public List<File> getPrescriptionFiles() {
        return prescriptionFiles;
    }

    public void setPrescriptionFiles(List<File> prescriptionFiles) {
        this.prescriptionFiles = prescriptionFiles;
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
