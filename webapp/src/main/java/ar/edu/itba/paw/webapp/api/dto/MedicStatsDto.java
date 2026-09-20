package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.MedicStats;

import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.net.URI;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class MedicStatsDto {

    private long uniquePatientsCount;
    private long upcomingAppointmentsCount;
    private long pendingExamsCount;
    private long pendingPrescriptionRequestsCount;
    private Links links;

    public MedicStatsDto() {
    }

    public static MedicStatsDto of(final String medicId,
                                   final long uniquePatientsCount,
                                   final long upcomingAppointmentsCount,
                                   final long pendingExamsCount,
                                   final long pendingPrescriptionRequestsCount,
                                   final UriInfo uriInfo) {
        final MedicStatsDto dto = new MedicStatsDto();
        dto.uniquePatientsCount = uniquePatientsCount;
        dto.upcomingAppointmentsCount = upcomingAppointmentsCount;
        dto.pendingExamsCount = pendingExamsCount;
        dto.pendingPrescriptionRequestsCount = pendingPrescriptionRequestsCount;

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("medics").path(medicId).path("stats").build();
        links.medic = uriInfo.getBaseUriBuilder().path("medics").path(medicId).build();
        links.patients = uriInfo.getBaseUriBuilder().path("patients").queryParam("medicId", medicId).build();
        links.appointments = uriInfo.getBaseUriBuilder().path("appointments").queryParam("medicId", medicId).build();
        links.exams = uriInfo.getBaseUriBuilder().path("exams").queryParam("medicId", medicId).build();
        links.prescriptions = uriInfo.getBaseUriBuilder().path("prescriptions").queryParam("medicId", medicId).build();
        links.prescriptionRequests = uriInfo.getBaseUriBuilder().path("prescription-requests").queryParam("medicId", medicId).build();
        links.schedules = uriInfo.getBaseUriBuilder().path("schedules").queryParam("medicId", medicId).build();
        dto.links = links;

        return dto;
    }

    public static MedicStatsDto fromStats(final String medicId, final MedicStats stats, final UriInfo uriInfo) {
        return of(medicId, stats.getUniquePatientsCount(), stats.getUpcomingAppointmentsCount(),
                stats.getPendingExamsCount(), stats.getPendingPrescriptionRequestsCount(), uriInfo);
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI medic;
        private URI patients;
        private URI appointments;
        private URI exams;
        private URI prescriptions;
        private URI prescriptionRequests;
        private URI schedules;
    }
}
