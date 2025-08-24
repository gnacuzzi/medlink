package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Model representing a medical exam
 */
public class Exam {
    private UUID id;
    private Appointment appointment;
    private Patient patient;
    private Medic medic;
    private String description;
    private String type;
    private byte[] orderFile;
    private byte[] resultFile;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public Exam() {
    }

    // Constructor with required fields
    public Exam(Appointment appointment, String description, byte[] orderFile) {
        this.appointment = appointment;
        this.description = description;
        this.orderFile = orderFile;
    }

    // Constructor with all fields
    public Exam(Appointment appointment, Patient patient, Medic medic, String description, String type,
            byte[] orderFile) {
        this.appointment = appointment;
        this.patient = patient;
        this.medic = medic;
        this.description = description;
        this.type = type;
        this.orderFile = orderFile;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public byte[] getOrderFile() {
        return orderFile;
    }

    public void setOrderFile(byte[] orderFile) {
        this.orderFile = orderFile;
    }

    public byte[] getResultFile() {
        return resultFile;
    }

    public void setResultFile(byte[] resultFile) {
        this.resultFile = resultFile;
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
