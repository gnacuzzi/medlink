package ar.edu.itba.paw.webapp.form;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

public class AppointmentForm {

    @NotNull(message = "{appointmentForm.medic.required}")
    private UUID medicId;

    @NotNull(message = "{appointmentForm.patient.required}")
    private UUID patientId;

    @NotNull(message = "{appointmentForm.appointmentDate.required}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate appointmentDate;

    @NotNull(message = "{appointmentForm.appointmentTime.required}")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime appointmentTime;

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

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    // Helper method to combine date and time into LocalDateTime
    public LocalDateTime getAppointmentAt() {
        if (appointmentDate != null && appointmentTime != null) {
            return LocalDateTime.of(appointmentDate, appointmentTime);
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
