package ar.edu.itba.paw.webapp.form;

import java.time.LocalTime;

import javax.validation.constraints.Pattern;

public class AppointmentDurationForm {
    @Pattern(regexp = "^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$", message = "{appointmentForm.duration.invalid}")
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
