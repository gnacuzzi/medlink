package ar.edu.itba.paw.webapp.form;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class AppointmentForm {

    @NotNull(message = "{appointmentForm.medic.required}")
    private UUID medicId;

    @NotNull(message = "{appointmentForm.patient.required}")
    private UUID patientId;

    @NotBlank(message = "{appointmentForm.appointmentDate.required}")
    private String appointmentDate;

    @NotBlank(message = "{appointmentForm.appointmentTime.required}")
    private String appointmentTime;

    @NotBlank(message = "{appointmentForm.reason.required}")
    private String reason;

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

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(String appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    // Helper method to combine date and time into LocalDateTime
    public LocalDateTime getAppointmentAt() {
        if (appointmentDate != null && !appointmentDate.trim().isEmpty() && 
            appointmentTime != null && !appointmentTime.trim().isEmpty()) {
            try {
                LocalDate date = LocalDate.parse(appointmentDate);
                LocalTime time = LocalTime.parse(appointmentTime);
                return LocalDateTime.of(date, time);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
