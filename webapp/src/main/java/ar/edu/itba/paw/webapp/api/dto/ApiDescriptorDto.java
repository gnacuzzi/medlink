package ar.edu.itba.paw.webapp.api.dto;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.ws.rs.core.UriInfo;
import java.net.URI;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class ApiDescriptorDto {

    private String name;
    private String version;
    private String description;
    private Links links;

    public ApiDescriptorDto() {
    }

    public static ApiDescriptorDto fromUriInfo(final UriInfo uriInfo) {
        final ApiDescriptorDto dto = new ApiDescriptorDto();
        dto.name = "Medlink API";
        dto.version = "1.0.0";
        dto.description = "API REST para pacientes, medicos, turnos, examenes y recetas.";

        final URI baseUri = uriInfo.getBaseUri();
        final Links links = new Links();
        links.self = baseUri;
        links.files = uriInfo.getBaseUriBuilder().path("files").build();
        links.patients = uriInfo.getBaseUriBuilder().path("patients").build();
        links.medics = uriInfo.getBaseUriBuilder().path("medics").build();
        links.appointments = uriInfo.getBaseUriBuilder().path("appointments").build();
        links.exams = uriInfo.getBaseUriBuilder().path("exams").build();
        links.prescriptions = uriInfo.getBaseUriBuilder().path("prescriptions").build();
        links.prescriptionRequests = uriInfo.getBaseUriBuilder().path("prescription-requests").build();
        links.schedules = uriInfo.getBaseUriBuilder().path("schedules").build();
        links.tokens = uriInfo.getBaseUriBuilder().path("tokens").build();

        dto.links = links;
        return dto;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getDescription() {
        return description;
    }

    public Links getLinks() {
        return links;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI files;
        private URI patients;
        private URI medics;
        private URI appointments;
        private URI exams;
        private URI prescriptions;
        private URI prescriptionRequests;
        private URI schedules;
        private URI tokens;

        public URI getSelf() {
            return self;
        }

        public URI getFiles() {
            return files;
        }

        public URI getPatients() {
            return patients;
        }

        public URI getMedics() {
            return medics;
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

        public URI getPrescriptionRequests() {
            return prescriptionRequests;
        }

        public URI getSchedules() {
            return schedules;
        }

        public URI getTokens() {
            return tokens;
        }
    }
}
