package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.model.Patient;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDate;
import java.util.function.Function;

public class PatientDto {

    private String id;  // UUID.toString()
    private String idNumber;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String email;
    private String mobile;
    private String coverageName;
    private String coveragePlan;
    private String affiliateNumber;

    private Links links;

    public static PatientDto fromPatient(Patient patient, UriInfo uriInfo) {
        PatientDto dto = new PatientDto();

        dto.id = patient.getId().toString();
        dto.idNumber = patient.getIdNumber();
        dto.firstName = patient.getFirstName();
        dto.lastName = patient.getLastName();
        dto.dateOfBirth = patient.getDateOfBirth();
        dto.email = patient.getEmail();
        dto.mobile = patient.getMobile();
        dto.coverageName = patient.getCoverageName();
        dto.coveragePlan = patient.getCoveragePlan();
        dto.affiliateNumber = patient.getAffiliateNumber();

        Links links = new Links();
        URI self = uriInfo.getBaseUriBuilder()
                .path("patients")
                .path(dto.id)
                .build();
        links.setSelf(self);

        dto.setLinks(links);

        return dto;
    }

    public static Function<Patient, PatientDto> patientMapper(final UriInfo uriInfo) {
        return patient -> fromPatient(patient, uriInfo);
    }

    public static class Links {
        private URI self;

        public URI getSelf() {
            return self;
        }

        public void setSelf(URI self) {
            this.self = self;
        }
    }

    // getters y setters

    public String getId() {
        return id;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobile;
    }

    public String getCoverageName() {
        return coverageName;
    }

    public String getCoveragePlan() {
        return coveragePlan;
    }

    public String getAffiliateNumber() {
        return affiliateNumber;
    }

    public Links getLinks() {
        return links;
    }

    public void setLinks(Links links) {
        this.links = links;
    }
}
