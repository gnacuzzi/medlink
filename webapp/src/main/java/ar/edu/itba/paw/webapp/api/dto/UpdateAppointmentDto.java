package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

public class UpdateAppointmentDto {

    @NotBlank
    @Pattern(regexp = "(?i)CANCELLED", message = "Only the CANCELLED status transition is supported")
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }
}
