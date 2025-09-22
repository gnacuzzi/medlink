package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Pattern;

public class AppointmentDurationForm {
    @Pattern(regexp = "^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$", message = "{appointmentForm.duration.invalid}")
    private String appointmentDuration;

    public AppointmentDurationForm() {
        // Default constructor
    }

    public String getAppointmentDuration() {
        return appointmentDuration;
    }

    public void setAppointmentDuration(String appointmentDuration) {
        this.appointmentDuration = appointmentDuration;
    }
}
