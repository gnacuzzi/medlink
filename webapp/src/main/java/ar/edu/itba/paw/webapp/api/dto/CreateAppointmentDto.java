package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class CreateAppointmentDto {

    private static final String UUID_PATTERN =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    @NotBlank
    @Pattern(regexp = UUID_PATTERN, message = "Invalid medic id")
    private String medicId;

    @NotBlank
    @Pattern(regexp = UUID_PATTERN, message = "Invalid patient id")
    private String patientId;

    @NotBlank
    private String appointmentAt;

    @NotBlank
    @Size(max = 255)
    private String reason;

    public String getMedicId() {
        return medicId;
    }

    public void setMedicId(final String medicId) {
        this.medicId = medicId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(final String patientId) {
        this.patientId = patientId;
    }

    public String getAppointmentAt() {
        return appointmentAt;
    }

    public void setAppointmentAt(final String appointmentAt) {
        this.appointmentAt = appointmentAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(final String reason) {
        this.reason = reason;
    }
}
