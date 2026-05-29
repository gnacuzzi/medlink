package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;
import java.util.List;

public class CreatePrescriptionDto {

    private String patientId;
    private String medicId;
    private String appointmentId;

    @NotBlank
    private String description;

    @NotBlank
    private String frequency;

    private List<String> fileIds;

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(final String patientId) {
        this.patientId = patientId;
    }

    public String getMedicId() {
        return medicId;
    }

    public void setMedicId(final String medicId) {
        this.medicId = medicId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(final String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(final String frequency) {
        this.frequency = frequency;
    }

    public List<String> getFileIds() {
        return fileIds;
    }

    public void setFileIds(final List<String> fileIds) {
        this.fileIds = fileIds;
    }
}
