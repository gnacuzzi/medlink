package ar.edu.itba.paw.webapp.form;

import java.time.LocalTime;

import javax.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

public class AppointmentDurationForm {
    @NotNull(message = "{appointmentForm.duration.required}")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime appointmentDuration;

    public AppointmentDurationForm() {
        // Default constructor
    }

    public LocalTime getAppointmentDuration() {
        return appointmentDuration;
    }

    public void setAppointmentDuration(LocalTime appointmentDuration) {
        this.appointmentDuration = appointmentDuration;
    }
}
