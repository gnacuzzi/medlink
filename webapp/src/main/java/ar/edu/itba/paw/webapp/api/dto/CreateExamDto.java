package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;
import java.util.List;

public class CreateExamDto {

    private String patientId;
    private String medicId;
    private String appointmentId;

    @NotBlank
    private String description;

    @NotBlank
    private String type;

    private List<String> orderFileIds;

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

    public String getType() {
        return type;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public List<String> getOrderFileIds() {
        return orderFileIds;
    }

    public void setOrderFileIds(final List<String> orderFileIds) {
        this.orderFileIds = orderFileIds;
    }
}
