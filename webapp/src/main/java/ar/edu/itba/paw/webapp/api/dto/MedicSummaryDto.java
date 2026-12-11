package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.Medic;

import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.math.BigDecimal;
import java.net.URI;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class MedicSummaryDto {

    private String id;
    private String firstName;
    private String lastName;
    private String licenseNumber;
    private String specialty;
    private String name;
    private String city;
    private String country;
    private Integer appointmentDurationMinutes;
    private BigDecimal appointmentPrice;
    private Links links;

    public MedicSummaryDto() {
    }

    public static MedicSummaryDto fromMedic(final Medic medic, final UriInfo uriInfo) {
        final MedicSummaryDto dto = new MedicSummaryDto();
        dto.id = medic.getId().toString();
        dto.firstName = medic.getFirstName();
        dto.lastName = medic.getLastName();
        dto.licenseNumber = medic.getLicenseNumber();
        dto.specialty = medic.getSpecialty();
        dto.name = medic.getName();
        dto.city = medic.getCity();
        dto.country = medic.getCountry();
        dto.appointmentDurationMinutes = medic.getAppointmentDuration() == null
                ? null
                : (medic.getAppointmentDuration().getHour() * 60) + medic.getAppointmentDuration().getMinute();
        dto.appointmentPrice = medic.getAppointmentPrice();

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("medics").path(dto.id).build();
        links.schedules = uriInfo.getBaseUriBuilder().path("schedules").queryParam("medicId", dto.id).build();
        dto.links = links;
        return dto;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI schedules;
    }
}
