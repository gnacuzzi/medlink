package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;

import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class PatientDto {

    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String mobile;
    private String idNumber;
    private LocalDate dateOfBirth;
    private Integer age;
    private String coverageName;
    private String coveragePlan;
    private String affiliateNumber;
    private Links links;

    public PatientDto() {
    }

    public static PatientDto fromPatient(final Patient patient, final UriInfo uriInfo) {
        final PatientDto dto = new PatientDto();
        dto.id = patient.getId().toString();
        dto.firstName = patient.getFirstName();
        dto.lastName = patient.getLastName();
        dto.email = patient.getEmail();
        dto.mobile = patient.getMobile();
        dto.idNumber = patient.getIdNumber();
        dto.dateOfBirth = patient.getDateOfBirth();
        dto.age = patient.getAge();
        dto.coverageName = patient.getCoverageName();
        dto.coveragePlan = patient.getCoveragePlan();
        dto.affiliateNumber = patient.getAffiliateNumber();

        final Links links = new Links();
        final String patientId = patient.getId().toString();
        links.self = uriInfo.getBaseUriBuilder().path("patients").path(patientId).build();
        links.appointments = uriInfo.getBaseUriBuilder().path("appointments")
                .queryParam("patientId", patientId)
                .build();
        links.exams = uriInfo.getBaseUriBuilder().path("exams")
                .queryParam("patientId", patientId)
                .build();
        links.prescriptions = uriInfo.getBaseUriBuilder().path("prescriptions")
                .queryParam("patientId", patientId)
                .build();
        dto.links = links;

        return dto;
    }

    public EntityTag entityTag(final LocalDateTime updatedAt) {
        return ApiCacheSupport.eTagOfRepresentation("patient-detail-v1", id, updatedAt, firstName, lastName, email,
                mobile, idNumber, dateOfBirth, age, coverageName, coveragePlan, affiliateNumber, links.self,
                links.appointments, links.exams, links.prescriptions);
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI appointments;
        private URI exams;
        private URI prescriptions;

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
    }
}
