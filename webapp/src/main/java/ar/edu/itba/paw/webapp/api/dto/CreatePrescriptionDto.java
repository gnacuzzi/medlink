package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

public class CreatePrescriptionDto {

    private static final String UUID_PATTERN =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    @Pattern(regexp = UUID_PATTERN, message = "Invalid patient id")
    private String patientId;
    @Pattern(regexp = UUID_PATTERN, message = "Invalid medic id")
    private String medicId;
    @Pattern(regexp = UUID_PATTERN, message = "Invalid appointment id")
    private String appointmentId;

    @NotBlank
    @Size(max = 255)
    private String description;

    @NotBlank
    @Size(max = 255)
    private String frequency;

    private List<@Pattern(regexp = UUID_PATTERN, message = "Invalid file id") String> fileIds;

    @AssertTrue(message = "Patient or appointment is required")
    public boolean isPatientOrAppointmentPresent() {
        return hasText(patientId) || hasText(appointmentId);
    }

    private boolean hasText(final String value) {
        return value != null && !value.trim().isEmpty();
    }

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
