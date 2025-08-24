package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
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
    private byte[] prescriptionFile;
    private boolean isBought;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public Prescription() {
    }

    // Constructor with required fields
    public Prescription(Appointment appointment, String frequency, String description, byte[] prescriptionFile) {
        this.appointment = appointment;
        this.frequency = frequency;
        this.description = description;
        this.prescriptionFile = prescriptionFile;
    }

    // Constructor with all fields
    public Prescription(Patient patient, Medic medic, Appointment appointment, String frequency, String description,
            byte[] prescriptionFile) {
        this.patient = patient;
        this.medic = medic;
        this.appointment = appointment;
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
