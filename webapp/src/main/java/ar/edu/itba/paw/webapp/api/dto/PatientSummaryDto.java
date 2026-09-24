package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.Patient;

import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.net.URI;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class PatientSummaryDto {

    private String id;
    private String firstName;
    private String lastName;
    private Links links;

    public PatientSummaryDto() {
    }

    public static PatientSummaryDto fromPatient(final Patient patient, final UriInfo uriInfo) {
        final PatientSummaryDto dto = new PatientSummaryDto();
        dto.id = patient.getId().toString();
        dto.firstName = patient.getFirstName();
        dto.lastName = patient.getLastName();

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("patients").path(dto.id).build();
        dto.links = links;
        return dto;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
    }
}
