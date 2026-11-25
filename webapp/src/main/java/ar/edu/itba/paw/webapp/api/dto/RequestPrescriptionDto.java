package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;

import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.net.URI;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class RequestPrescriptionDto {

    private String id;
    private String patientReason;
    private String doctorNotes;
    private String status;
    private String createdAt;
    private String updatedAt;
    private Links links;

    public RequestPrescriptionDto() {
    }

    public static RequestPrescriptionDto fromRequest(final RequestPrescription request, final UriInfo uriInfo) {
        final RequestPrescriptionDto dto = new RequestPrescriptionDto();
        dto.id = request.getId().toString();
        dto.patientReason = request.getPatientReason();
        dto.doctorNotes = request.getDoctorNotes();
        dto.status = request.getStatus() == null ? null : request.getStatus().name();
        dto.createdAt = request.getCreatedAt() == null ? null : request.getCreatedAt().toString();
        dto.updatedAt = request.getUpdatedAt() == null ? null : request.getUpdatedAt().toString();

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("prescription-requests").path(dto.id).build();
        if (request.getOldPrescription() != null) {
            links.oldPrescription = uriInfo.getBaseUriBuilder().path("prescriptions")
                    .path(request.getOldPrescription().getId().toString()).build();
        }
        if (request.getNewPrescription() != null) {
            links.newPrescription = uriInfo.getBaseUriBuilder().path("prescriptions")
                    .path(request.getNewPrescription().getId().toString()).build();
        }
        if (request.getPatient() != null) {
            links.patient = uriInfo.getBaseUriBuilder().path("patients")
                    .path(request.getPatient().getId().toString()).build();
        }
        if (request.getMedic() != null) {
            links.medic = uriInfo.getBaseUriBuilder().path("medics")
                    .path(request.getMedic().getId().toString()).build();
        }
        dto.links = links;

        return dto;
    }

    public EntityTag entityTag() {
        return ApiCacheSupport.eTagOfRepresentation("prescription-request-detail-v1", id, patientReason, doctorNotes,
                status, createdAt, updatedAt, links.self, links.oldPrescription, links.newPrescription, links.patient,
                links.medic);
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI oldPrescription;
        private URI newPrescription;
        private URI patient;
        private URI medic;
    }
}
