package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.Exam;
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
public class ExamDto {

    private String id;
    private String appointmentId;
    private String patientId;
    private String medicId;
    private String description;
    private String type;
    private String resultResponse;
    private String status;
    private String orderFolderId;
    private String resultFolderId;
    private String createdAt;
    private String updatedAt;
    private Links links;

    public ExamDto() {
    }

    public static ExamDto fromExam(final Exam exam, final UriInfo uriInfo) {
        final ExamDto dto = new ExamDto();
        dto.id = exam.getId().toString();
        dto.appointmentId = exam.getAppointment() == null ? null : exam.getAppointment().getId().toString();
        dto.patientId = exam.getPatient() == null ? null : exam.getPatient().getId().toString();
        dto.medicId = exam.getMedic() == null ? null : exam.getMedic().getId().toString();
        dto.description = exam.getDescription();
        dto.type = exam.getType();
        dto.resultResponse = exam.getResultResponse();
        dto.status = exam.getStatus() == null ? null : exam.getStatus().name();
        dto.orderFolderId = exam.getOrderFolderId() == null ? null : exam.getOrderFolderId().toString();
        dto.resultFolderId = exam.getResultFolderId() == null ? null : exam.getResultFolderId().toString();
        dto.createdAt = exam.getCreatedAt() == null ? null : exam.getCreatedAt().toString();
        dto.updatedAt = exam.getUpdatedAt() == null ? null : exam.getUpdatedAt().toString();

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("exams").path(dto.id).build();
        if (dto.appointmentId != null) {
            links.appointment = uriInfo.getBaseUriBuilder().path("appointments").path(dto.appointmentId).build();
        }
        if (dto.patientId != null) {
            links.patient = uriInfo.getBaseUriBuilder().path("patients").path(dto.patientId).build();
        }
        if (dto.medicId != null) {
            links.medic = uriInfo.getBaseUriBuilder().path("medics").path(dto.medicId).build();
        }
        if (exam.getOrderFiles() != null && !exam.getOrderFiles().isEmpty()) {
            links.orderFiles = mapFiles(exam.getOrderFiles(), uriInfo);
        }
        if (exam.getResultFiles() != null && !exam.getResultFiles().isEmpty()) {
            links.resultFiles = mapFiles(exam.getResultFiles(), uriInfo);
        }
        dto.links = links;

        return dto;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI appointment;
        private URI patient;
        private URI medic;
        private List<URI> orderFiles;
        private List<URI> resultFiles;
    }

    private static List<URI> mapFiles(final List<File> files, final UriInfo uriInfo) {
        return files.stream()
                .map(file -> uriInfo.getBaseUriBuilder().path("files").path(file.getId().toString()).build())
                .collect(Collectors.toList());
    }
}
