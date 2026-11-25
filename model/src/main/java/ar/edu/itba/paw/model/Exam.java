package ar.edu.itba.paw.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "exams")
public class Exam {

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

    @Column(nullable = false)
    private String description;

    @Column(length = 64)
    private String type;

    @Column(name = "order_folder_id", nullable = false)
    private UUID orderFolderId;

    @Column(name = "result_folder_id")
    private UUID resultFolderId;

    @Transient
    private List<File> orderFiles;

    @Transient
    private List<File> resultFiles;

    @Column(name = "result_response")
    private String resultResponse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExamStatus status;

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
            status = ExamStatus.PENDING_PATIENT;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = ResourceRevision.next(updatedAt);
    }


    // Default constructor
    public Exam() {
    }

    // Constructor with required fields
    public Exam(Appointment appointment, String description, UUID orderFolderId) {
        this.appointment = appointment;
        this.description = description;
        this.orderFolderId = orderFolderId;
    }

    // Constructor with all fields
    public Exam(Appointment appointment, Patient patient, Medic medic, String description, String type, UUID orderFolderId) {
        this.appointment = appointment;
        this.patient = patient;
        this.medic = medic;
        this.description = description;
        this.type = type;
        this.orderFolderId = orderFolderId;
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

    public UUID getOrderFolderId() {
        return orderFolderId;
    }

    public void setOrderFolderId(UUID orderFolderId) {
        this.orderFolderId = orderFolderId;
    }

    public UUID getResultFolderId() {
        return resultFolderId;
    }

    public void setResultFolderId(UUID resultFolderId) {
        this.resultFolderId = resultFolderId;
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

    public ExamStatus getStatus() {
        return status;
    }

    public void setStatus(ExamStatus status) {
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
