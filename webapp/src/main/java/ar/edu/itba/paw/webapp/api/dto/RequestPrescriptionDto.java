package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.RequestPrescription;

import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.net.URI;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class RequestPrescriptionDto {

    private String id;
    private String oldPrescriptionId;
    private String newPrescriptionId;
    private String medicId;
    private String patientId;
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
        dto.oldPrescriptionId = request.getOldPrescription() == null ? null : request.getOldPrescription().getId().toString();
        dto.newPrescriptionId = request.getNewPrescription() == null ? null : request.getNewPrescription().getId().toString();
        dto.medicId = request.getMedic() == null ? null : request.getMedic().getId().toString();
        dto.patientId = request.getPatient() == null ? null : request.getPatient().getId().toString();
        dto.patientReason = request.getPatientReason();
        dto.doctorNotes = request.getDoctorNotes();
        dto.status = request.getStatus() == null ? null : request.getStatus().name();
        dto.createdAt = request.getCreatedAt() == null ? null : request.getCreatedAt().toString();
        dto.updatedAt = request.getUpdatedAt() == null ? null : request.getUpdatedAt().toString();

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("prescription-requests").path(dto.id).build();
        if (dto.oldPrescriptionId != null) {
            links.oldPrescription = uriInfo.getBaseUriBuilder().path("prescriptions").path(dto.oldPrescriptionId).build();
        }
        if (dto.newPrescriptionId != null) {
            links.newPrescription = uriInfo.getBaseUriBuilder().path("prescriptions").path(dto.newPrescriptionId).build();
        }
        if (dto.patientId != null) {
            links.patient = uriInfo.getBaseUriBuilder().path("patients").path(dto.patientId).build();
        }
        if (dto.medicId != null) {
            links.medic = uriInfo.getBaseUriBuilder().path("medics").path(dto.medicId).build();
        }
        dto.links = links;

        return dto;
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
