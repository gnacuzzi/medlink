package ar.edu.itba.paw.model.dto;

import java.util.List;
import java.util.UUID;

import ar.edu.itba.paw.model.File;

public class CreateExamRequestDto {
    // TODO: setear appointment
    // private UUID appointmentId;
    private UUID patientId;
    private UUID medicId;
    private String description;
    private String type;
    private List<File> orderFiles;

    public CreateExamRequestDto() {
    }

    public CreateExamRequestDto(UUID patientId, UUID medicId, String description, String type, List<File> orderFiles) {
        this.patientId = patientId;
        this.medicId = medicId;
        this.description = description;
        this.type = type;
        this.orderFiles = orderFiles;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public void setMedicId(UUID medicId) {
        this.medicId = medicId;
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

    public void setOrderFiles(List<File> orderFile) {
        this.orderFiles = orderFile;
    }

}
