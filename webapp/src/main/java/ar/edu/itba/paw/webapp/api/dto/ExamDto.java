package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.UriInfo;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.net.URI;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class ExamDto {

    private String id;
    private String description;
    private String type;
    private String resultResponse;
    private String status;
    private String createdAt;
    private String updatedAt;
    private Links links;

    public ExamDto() {
    }

    public static ExamDto fromExam(final Exam exam, final UriInfo uriInfo) {
        final ExamDto dto = new ExamDto();
        dto.id = exam.getId().toString();
        dto.description = exam.getDescription();
        dto.type = exam.getType();
        dto.resultResponse = exam.getResultResponse();
        dto.status = exam.getStatus() == null ? null : exam.getStatus().name();
        dto.createdAt = exam.getCreatedAt() == null ? null : exam.getCreatedAt().toString();
        dto.updatedAt = exam.getUpdatedAt() == null ? null : exam.getUpdatedAt().toString();

        final Links links = new Links();
        links.self = uriInfo.getBaseUriBuilder().path("exams").path(dto.id).build();
        if (exam.getAppointment() != null) {
            links.appointment = uriInfo.getBaseUriBuilder().path("appointments")
                    .path(exam.getAppointment().getId().toString()).build();
        }
        if (exam.getPatient() != null) {
            links.patient = uriInfo.getBaseUriBuilder().path("patients")
                    .path(exam.getPatient().getId().toString()).build();
        }
        if (exam.getMedic() != null) {
            links.medic = uriInfo.getBaseUriBuilder().path("medics")
                    .path(exam.getMedic().getId().toString()).build();
        }
        links.orderFiles = uriInfo.getBaseUriBuilder().path("files")
                .queryParam("examId", dto.id).queryParam("role", "ORDER").build();
        links.resultFiles = uriInfo.getBaseUriBuilder().path("files")
                .queryParam("examId", dto.id).queryParam("role", "RESULT").build();
        dto.links = links;

        return dto;
    }

    public EntityTag entityTag() {
        return ApiCacheSupport.eTagOfRepresentation("exam-detail-v1", id, description, type, resultResponse, status,
                createdAt, updatedAt, links.self, links.appointment, links.patient, links.medic, links.orderFiles,
                links.resultFiles);
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI appointment;
        private URI patient;
        private URI medic;
        private URI orderFiles;
        private URI resultFiles;
    }
}
