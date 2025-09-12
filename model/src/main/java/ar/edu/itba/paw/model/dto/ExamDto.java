package ar.edu.itba.paw.model.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;

public class ExamDto {
    private UUID id;
    // TODO: setear appointment
    // private AppointmentDto appointment;
    private Patient patient;
    private Medic medic;
    private String description;
    private String type;
    private List<File> orderFiles;
    private List<File> resultFiles;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ExamDto() {
    }

    public ExamDto(UUID id, Patient patient, Medic medic, String description, String type, List<File> orderFiles,
            List<File> resultFiles, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.patient = patient;
        this.medic = medic;
        this.description = description;
        this.type = type;
        this.orderFiles = orderFiles;
        this.resultFiles = resultFiles;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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
