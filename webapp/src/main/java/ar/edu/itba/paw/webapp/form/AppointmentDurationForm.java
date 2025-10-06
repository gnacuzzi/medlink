package ar.edu.itba.paw.webapp.form;

import java.time.LocalTime;

import javax.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

public class AppointmentDurationForm {
    @NotNull(message = "{appointmentForm.duration.required}")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime duration;

    public AppointmentDurationForm() {
        // Default constructor
    }

    public LocalTime getDuration() {
        return duration;
    }

    public void setDuration(LocalTime appointmentDuration) {
        this.duration = appointmentDuration;
    }
}
