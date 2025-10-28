package ar.edu.itba.paw.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "prescriptions")
public class Prescription {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "appointment_id", nullable = true)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medic_id", nullable = false)
    private Medic medic;

    @Column(nullable = false, length = 255)
    private String frequency;

    @Column(nullable = false)
    private String description;

    @Column(name = "prescription_folder_id", nullable = false)
    private UUID prescriptionFolderId;

    @Transient
    private List<File> prescriptionFiles;

    @Column(name = "is_bought")
    private boolean isBought;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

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

    public UUID getPrescriptionFolderId() {
        return prescriptionFolderId;
    }

    public void setPrescriptionFolderId(UUID prescriptionFolderId) {
        this.prescriptionFolderId = prescriptionFolderId;
    }
}
