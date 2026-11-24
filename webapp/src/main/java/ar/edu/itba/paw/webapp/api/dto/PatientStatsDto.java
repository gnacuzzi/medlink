package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.PatientStats;

import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.net.URI;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class PatientStatsDto {

    private long uniqueMedicsCount;
    private long upcomingAppointmentsCount;
    private long pendingExamsCount;
    private long activePrescriptionsCount;
    private Links links;

    public PatientStatsDto() {
    }

    public static PatientStatsDto of(final String patientId,
                                     final long uniqueMedicsCount,
                                     final long upcomingAppointmentsCount,
                                     final long pendingExamsCount,
                                     final long activePrescriptionsCount,
                                     final UriInfo uriInfo) {
        final PatientStatsDto dto = new PatientStatsDto();
        dto.uniqueMedicsCount = uniqueMedicsCount;
        dto.upcomingAppointmentsCount = upcomingAppointmentsCount;
        dto.pendingExamsCount = pendingExamsCount;
        dto.activePrescriptionsCount = activePrescriptionsCount;

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("patients").path(patientId).path("stats").build();
        links.patient = uriInfo.getBaseUriBuilder().path("patients").path(patientId).build();
        links.medics = uriInfo.getBaseUriBuilder().path("medics").queryParam("patientId", patientId).build();
        links.appointments = uriInfo.getBaseUriBuilder().path("appointments").queryParam("patientId", patientId).build();
        links.exams = uriInfo.getBaseUriBuilder().path("exams").queryParam("patientId", patientId).build();
        links.prescriptions = uriInfo.getBaseUriBuilder().path("prescriptions").queryParam("patientId", patientId).build();
        links.prescriptionRequests = uriInfo.getBaseUriBuilder().path("prescription-requests").queryParam("patientId", patientId).build();
        dto.links = links;

        return dto;
    }

    public static PatientStatsDto fromStats(final String patientId, final PatientStats stats, final UriInfo uriInfo) {
        return of(patientId, stats.getUniqueMedicsCount(), stats.getUpcomingAppointmentsCount(),
                stats.getPendingExamsCount(), stats.getActivePrescriptionsCount(), uriInfo);
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI patient;
        private URI medics;
        private URI appointments;
        private URI exams;
        private URI prescriptions;
        private URI prescriptionRequests;
    }
}
