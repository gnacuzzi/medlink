package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Model representing a medical exam
 */
public class Exam {
    private UUID id;
    private Appointment appointment;
    private String description;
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
