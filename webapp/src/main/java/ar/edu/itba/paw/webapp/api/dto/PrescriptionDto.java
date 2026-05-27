package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.File;

import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class PrescriptionDto {

    private String id;
    private String appointmentId;
    private String patientId;
    private String medicId;
    private String frequency;
    private String description;
    private Boolean bought;
    private String prescriptionFolderId;
    private String createdAt;
    private String updatedAt;
    private Links links;

    public PrescriptionDto() {
    }

    public static PrescriptionDto fromPrescription(final Prescription prescription, final UriInfo uriInfo) {
        final PrescriptionDto dto = new PrescriptionDto();
        dto.id = prescription.getId().toString();
        dto.appointmentId = prescription.getAppointment() == null ? null : prescription.getAppointment().getId().toString();
        dto.patientId = prescription.getPatient() == null ? null : prescription.getPatient().getId().toString();
        dto.medicId = prescription.getMedic() == null ? null : prescription.getMedic().getId().toString();
        dto.frequency = prescription.getFrequency();
        dto.description = prescription.getDescription();
        dto.bought = prescription.isBought();
        dto.prescriptionFolderId = prescription.getPrescriptionFolderId() == null ? null : prescription.getPrescriptionFolderId().toString();
        dto.createdAt = prescription.getCreatedAt() == null ? null : prescription.getCreatedAt().toString();
        dto.updatedAt = prescription.getUpdatedAt() == null ? null : prescription.getUpdatedAt().toString();

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("prescriptions").path(dto.id).build();
        if (dto.appointmentId != null) {
            links.appointment = uriInfo.getBaseUriBuilder().path("appointments").path(dto.appointmentId).build();
        }
        if (dto.patientId != null) {
            links.patient = uriInfo.getBaseUriBuilder().path("patients").path(dto.patientId).build();
        }
        if (dto.medicId != null) {
            links.medic = uriInfo.getBaseUriBuilder().path("medics").path(dto.medicId).build();
        }
        if (prescription.getPrescriptionFiles() != null && !prescription.getPrescriptionFiles().isEmpty()) {
            links.files = prescription.getPrescriptionFiles().stream()
                    .map(file -> uriInfo.getBaseUriBuilder().path("files").path(file.getId().toString()).build())
                    .collect(Collectors.toList());
        }
        links.requests = uriInfo.getBaseUriBuilder().path("prescription-requests")
                .queryParam("oldPrescriptionId", dto.id)
                .build();
        dto.links = links;

        return dto;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI appointment;
        private URI patient;
        private URI medic;
        private List<URI> files;
        private URI requests;
    }
}
