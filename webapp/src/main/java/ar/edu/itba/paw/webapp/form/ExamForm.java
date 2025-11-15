package ar.edu.itba.paw.webapp.form;

import java.util.List;
import java.util.UUID;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.springframework.web.multipart.MultipartFile;

import ar.edu.itba.paw.webapp.constraints.NotEmptyFiles;

public class ExamForm {
    private UUID appointmentId;

    @NotNull(message = "{examForm.medic.required}")
    private UUID medicId;

    @NotNull(message = "{examForm.patient.required}")
    private UUID patientId;

    @NotBlank(message = "{examForm.description.required}")
    private String description;

    @NotBlank(message = "{examForm.type.required}")
    private String type;

    @NotEmptyFiles(message = "{examForm.orderFiles.required}")
    private List<MultipartFile> orderFiles;

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(UUID appointmentId) {
        this.appointmentId = appointmentId;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public void setMedicId(UUID medicId) {
        this.medicId = medicId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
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

    public List<MultipartFile> getOrderFiles() {
        return orderFiles;
    }

    public void setOrderFiles(List<MultipartFile> orderFiles) {
        this.orderFiles = orderFiles;
    }
}
