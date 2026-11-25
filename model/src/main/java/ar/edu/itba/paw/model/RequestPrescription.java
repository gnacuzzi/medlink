package ar.edu.itba.paw.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "request_prescriptions")
public class RequestPrescription {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "old_prescription_id", nullable = false)
    private Prescription oldPrescription;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "new_prescription_id", nullable = true)
    private Prescription newPrescription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medic_id", nullable = false)
    private Medic medic;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "patient_reason", nullable = false, columnDefinition = "text")
    private String patientReason;

    @Column(name = "doctor_notes", columnDefinition = "text")
    private String doctorNotes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestPrescriptionStatus status;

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
        if (status == null) {
            status = RequestPrescriptionStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = ResourceRevision.next(updatedAt);
    }

    public RequestPrescription() {}

    public RequestPrescription(Prescription oldPrescription, Medic medic, Patient patient, String patientReason) {
        this.oldPrescription = oldPrescription;
        this.medic = medic;
        this.patient = patient;
        this.patientReason = patientReason;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Prescription getOldPrescription() {
        return oldPrescription;
    }

    public void setOldPrescription(Prescription oldPrescription) {
        this.oldPrescription = oldPrescription;
    }

    public Prescription getNewPrescription() {
        return newPrescription;
    }

    public void setNewPrescription(Prescription newPrescription) {
        this.newPrescription = newPrescription;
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

    public String getPatientReason() {
        return patientReason;
    }

    public void setPatientReason(String patientReason) {
        this.patientReason = patientReason;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }

    public RequestPrescriptionStatus getStatus() {
        return status;
    }

    public void setStatus(RequestPrescriptionStatus status) {
        this.status = status;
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

