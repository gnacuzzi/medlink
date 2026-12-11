package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.Medic;

import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class MedicDto {

    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String mobile;
    private String licenseNumber;
    private String specialty;
    private String name;
    private String address;
    private String city;
    private String postalCode;
    private String country;
    private Integer appointmentDurationMinutes;
    private BigDecimal appointmentPrice;
    private List<String> acceptedCoverageNames;
    private Links links;

    public MedicDto() {
    }

    public static MedicDto fromMedic(final Medic medic, final UriInfo uriInfo) {
        final MedicDto dto = new MedicDto();
        dto.id = medic.getId().toString();
        dto.firstName = medic.getFirstName();
        dto.lastName = medic.getLastName();
        dto.email = medic.getEmail();
        dto.mobile = medic.getMobile();
        dto.licenseNumber = medic.getLicenseNumber();
        dto.specialty = medic.getSpecialty();
        dto.name = medic.getName();
        dto.address = medic.getAddress();
        dto.city = medic.getCity();
        dto.postalCode = medic.getPostalCode();
        dto.country = medic.getCountry();
        dto.appointmentDurationMinutes = medic.getAppointmentDuration() == null
                ? null
                : (medic.getAppointmentDuration().getHour() * 60) + medic.getAppointmentDuration().getMinute();
        dto.appointmentPrice = medic.getAppointmentPrice();
        dto.acceptedCoverageNames = medic.getAcceptedCoverageNames().stream().sorted().toList();

        final Links links = new Links();
        final String medicId = medic.getId().toString();
        links.self = uriInfo.getBaseUriBuilder().path("medics").path(medicId).build();
        links.appointments = uriInfo.getBaseUriBuilder().path("appointments")
                .queryParam("medicId", medicId)
                .build();
        links.exams = uriInfo.getBaseUriBuilder().path("exams")
                .queryParam("medicId", medicId)
                .build();
        links.prescriptions = uriInfo.getBaseUriBuilder().path("prescriptions")
                .queryParam("medicId", medicId)
                .build();
        links.schedules = uriInfo.getBaseUriBuilder().path("schedules")
                .queryParam("medicId", medicId)
                .build();
        dto.links = links;

        return dto;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI appointments;
        private URI exams;
        private URI prescriptions;
        private URI schedules;

        public URI getSelf() {
            return self;
        }

        public URI getAppointments() {
            return appointments;
        }

        public URI getExams() {
            return exams;
        }

        public URI getPrescriptions() {
            return prescriptions;
        }

        public URI getSchedules() {
            return schedules;
        }
    }
}
