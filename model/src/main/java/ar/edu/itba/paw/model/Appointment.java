package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Model representing a medical appointment
 */
public class Appointment {
    private UUID id;
    private Medic medic;
    private Patient patient;
    private MedicOfficeLocation officeLocation;
    private LocalDateTime appointmentAt;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public Appointment() {
    }

    // Constructor with required fields
    public Appointment(Medic medic, Patient patient, LocalDateTime appointmentAt, String reason) {
        this.medic = medic;
        this.patient = patient;
        this.appointmentAt = appointmentAt;
        this.reason = reason;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Medic getMedic() {
        return medic;
    }

    public void setMedic(Medic medic) {
        this.medic = medic;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public MedicOfficeLocation getOfficeLocation() {
        return officeLocation;
    }

    public void setOfficeLocation(MedicOfficeLocation officeLocation) {
        this.officeLocation = officeLocation;
    }

    public LocalDateTime getAppointmentAt() {
        return appointmentAt;
    }

    public void setAppointmentAt(LocalDateTime appointmentAt) {
        this.appointmentAt = appointmentAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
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
