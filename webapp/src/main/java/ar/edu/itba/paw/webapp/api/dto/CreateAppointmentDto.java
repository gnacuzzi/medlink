package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class CreateAppointmentDto {

    @NotNull
    private String medicId;

    @NotNull
    private String patientId;

    @NotNull
    private String appointmentAt;

    @NotBlank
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
