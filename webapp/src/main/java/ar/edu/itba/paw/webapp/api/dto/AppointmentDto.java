package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.Appointment;

import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.net.URI;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class AppointmentDto {

    private String id;
    private String appointmentAt;
    private String reason;
    private Integer durationMinutes;
    private String status;
    private String createdAt;
    private String updatedAt;
    private String medicId;
    private String medicName;
    private String patientId;
    private String patientName;
    private Links links;

    public AppointmentDto() {
    }

    public static AppointmentDto fromAppointment(final Appointment appointment, final UriInfo uriInfo) {
        final AppointmentDto dto = new AppointmentDto();
        dto.id = appointment.getId().toString();
        dto.appointmentAt = appointment.getAppointmentAt() == null ? null : appointment.getAppointmentAt().toString();
        dto.reason = appointment.getReason();
        dto.durationMinutes = appointment.getDuration() == null
                ? null
                : (appointment.getDuration().getHour() * 60) + appointment.getDuration().getMinute();
        dto.status = appointment.getDerivedStatus();
        dto.createdAt = appointment.getCreatedAt() == null ? null : appointment.getCreatedAt().toString();
        dto.updatedAt = appointment.getUpdatedAt() == null ? null : appointment.getUpdatedAt().toString();

        if (appointment.getMedic() != null) {
            dto.medicId = appointment.getMedic().getId().toString();
            dto.medicName = appointment.getMedic().getFirstName() + " " + appointment.getMedic().getLastName();
        }
        if (appointment.getPatient() != null) {
            dto.patientId = appointment.getPatient().getId().toString();
            dto.patientName = appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName();
        }

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("appointments").path(dto.id).build();
        if (dto.medicId != null) {
            links.medic = uriInfo.getBaseUriBuilder().path("medics").path(dto.medicId).build();
        }
        if (dto.patientId != null) {
            links.patient = uriInfo.getBaseUriBuilder().path("patients").path(dto.patientId).build();
        }
        links.exams = uriInfo.getBaseUriBuilder().path("exams").queryParam("appointmentId", dto.id).build();
        links.prescriptions = uriInfo.getBaseUriBuilder().path("prescriptions").queryParam("appointmentId", dto.id).build();
        dto.links = links;

        return dto;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI medic;
        private URI patient;
        private URI exams;
        private URI prescriptions;
    }

    public void setStatus(final String status) {
        this.status = status;
    }
}
