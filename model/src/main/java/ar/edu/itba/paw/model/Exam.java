package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.List;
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
    private List<File> orderFiles;
    private List<File> resultFiles;
    private String resultResponse;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public Exam() {
    }

    // Constructor with required fields
    public Exam(Appointment appointment, String description, List<File> orderFiles) {
        this.appointment = appointment;
        this.description = description;
        this.orderFiles = orderFiles;
    }

    // Constructor with all fields
    public Exam(Appointment appointment, Patient patient, Medic medic, String description, String type,
            List<File> orderFiles) {
        this.appointment = appointment;
        this.patient = patient;
        this.medic = medic;
        this.description = description;
        this.type = type;
        this.orderFiles = orderFiles;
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

    public List<File> getOrderFiles() {
        return orderFiles;
    }

    public void setOrderFiles(List<File> orderFiles) {
        this.orderFiles = orderFiles;
    }

    public List<File> getResultFiles() {
        return resultFiles;
    }

    public void setResultFiles(List<File> resultFiles) {
        this.resultFiles = resultFiles;
    }

    public String getResultResponse() {
        return resultResponse;
    }

    public void setResultResponse(String resultResponse) {
        this.resultResponse = resultResponse;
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
