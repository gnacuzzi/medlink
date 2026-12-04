package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateExamCommand;
import ar.edu.itba.paw.interfaces.UpdateExamCommand;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamFilter;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiCollectionResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiParameters;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.dto.CreateExamDto;
import ar.edu.itba.paw.webapp.api.dto.ExamDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateExamDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import javax.ws.rs.PATCH;
import ar.edu.itba.paw.webapp.auth.ApiSecurityContext;
import org.springframework.stereotype.Controller;

import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("exams")
@Controller
@Produces({VndMediaType.EXAM_V1, MediaType.APPLICATION_JSON})
public class ExamResource {

    private static final String STRING_DATA_RIGHT_TRUNCATION = "22001";
    private static final int LEGACY_TEXT_LIMIT = 255;

    private final ExamService examService;

    @Context
    private UriInfo uriInfo;

    public ExamResource(final ExamService examService) {
        this.examService = examService;
    }

    @GET
    public Response getExams(@QueryParam("appointmentId") final String appointmentId,
                             @QueryParam("patientId") final String patientId,
                             @QueryParam("medicId") final String medicId,
                             @QueryParam("type") final String type,
                             @QueryParam("status") final String status,
                             @QueryParam("page") @DefaultValue(PaginationConstants.DEFAULT_PAGE_PARAM) final int page,
                             @QueryParam("pageSize") @DefaultValue(PaginationConstants.DEFAULT_PAGE_SIZE_PARAM) final int pageSize) {
        final ExamFilter filter = buildFilter(appointmentId, patientId, medicId, type, status, page, pageSize);
        if (filter == null) {
            return ApiProblemResponses.response(400, "Invalid exam filters.", uriInfo);
        }

        final PaginatedResult<Exam> result = examService.findAll(filter, ApiSecurityContext.actor());

        final List<ExamDto> body = result.getItems().stream()
                .map(exam -> ExamDto.fromExam(exam, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<ExamDto>> entity = new GenericEntity<List<ExamDto>>(body) { };

        return ApiCollectionResponses.paginated(entity, result, uriInfo);
    }

    @GET
    @Path("{id}")
    public Response getExam(@PathParam("id") final String id,
                    @Context final Request request) {
        final Optional<Exam> examOpt = findExam(id, ApiSecurityContext.actor());
        if (!examOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Exam not found.", uriInfo);
        }
        final ExamDto detail = ExamDto.fromExam(examOpt.get(), uriInfo);
        final EntityTag eTag = detail.entityTag();
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }

        return Response.ok(detail)
                .tag(eTag)
                .cacheControl(ApiCacheSupport.revalidate())
                .build();
    }

    @POST
    @Consumes({VndMediaType.EXAM_V1, MediaType.APPLICATION_JSON})
    public Response createExam(@NotNull @Valid final CreateExamDto requestDto) {
        final Exam persisted;
        try {
            persisted = examService.create(toCreateCommand(requestDto), ApiSecurityContext.actor());
        } catch (RuntimeException exception) {
            throw examTextLengthError(exception, "description", requestDto.getDescription());
        }

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("exams")
                        .path(persisted.getId().toString())
                        .build())
                .entity(ExamDto.fromExam(persisted, uriInfo))
                .build();
    }

    @PATCH
    @Path("{id}")
    @Consumes({VndMediaType.EXAM_V1, MediaType.APPLICATION_JSON})
    public Response updateExam(@PathParam("id") final String id,
                               @NotNull @Valid final UpdateExamDto requestDto,
                               @HeaderParam("If-Match") final String ifMatch) {
        final UUID examId = ApiParameters.requiredUuid(id, "Invalid exam id");
        final Exam updated;
        try {
            updated = examService.update(toUpdateCommand(examId, requestDto), ApiSecurityContext.actor(),
                    ApiCacheSupport.requireIfMatch(ifMatch, exam -> ExamDto.fromExam(exam, uriInfo).entityTag()));
        } catch (RuntimeException exception) {
            throw examTextLengthError(exception, "resultComment", requestDto.getResultComment());
        }
        final ExamDto detail = ExamDto.fromExam(updated, uriInfo);
        return Response.ok(detail).tag(detail.entityTag()).build();
    }

    private RuntimeException examTextLengthError(final RuntimeException exception, final String field, final String text) {
        if (text != null && text.codePointCount(0, text.length()) > LEGACY_TEXT_LIMIT) {
            for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && STRING_DATA_RIGHT_TRUNCATION.equals(sql.getSQLState())) {
                    return new ApiValidationException("The text exceeds the 255-character storage limit.",
                            Map.of(field, "examTextExceedsStorageLimit"));
                }
            }
        }
        return exception;
    }

    private Optional<Exam> findExam(final String id, final AuthenticatedActor actor) {
        final UUID examId = ApiParameters.optionalUuid(id);
        return examId == null ? Optional.empty() : examService.findById(examId, actor);
    }

    private CreateExamCommand toCreateCommand(final CreateExamDto requestDto) {
        return new CreateExamCommand(
                ApiParameters.optionalUuid(requestDto.getPatientId()),
                ApiParameters.optionalUuid(requestDto.getMedicId()),
                ApiParameters.optionalUuid(requestDto.getAppointmentId()),
                requestDto.getDescription(),
                requestDto.getType(),
                ApiParameters.uuidList(requestDto.getOrderFileIds(), "Invalid file id")
        );
    }

    private UpdateExamCommand toUpdateCommand(final UUID examId, final UpdateExamDto requestDto) {
        return new UpdateExamCommand(
                examId,
                parseUpdateStatus(requestDto.getStatus()),
                requestDto.getResultFileIds() == null
                        ? null
                        : ApiParameters.uuidList(requestDto.getResultFileIds(), "Invalid file id"),
                requestDto.getResultComment()
        );
    }

    private ExamStatus parseUpdateStatus(final String value) {
        if (value == null) {
            return null;
        }
        final String normalized = value.trim().toUpperCase();
        if ("RESULTS_AVAILABLE".equals(normalized)) {
            return ExamStatus.PENDING_DOCTOR;
        }
        return ApiParameters.requiredEnum(normalized, ExamStatus.class, "Invalid exam status");
    }

    private ExamFilter buildFilter(final String appointmentId,
                                   final String patientId,
                                   final String medicId,
                                   final String type,
                                   final String status,
                                   final int page,
                                   final int pageSize) {
        final UUID appointmentUuid = ApiParameters.optionalUuid(appointmentId);
        final UUID patientUuid = ApiParameters.optionalUuid(patientId);
        final UUID medicUuid = ApiParameters.optionalUuid(medicId);
        final ExamStatus examStatus = ApiParameters.optionalEnum(status, ExamStatus.class);

        if ((appointmentId != null && appointmentUuid == null)
                || (patientId != null && patientUuid == null)
                || (medicId != null && medicUuid == null)
                || (status != null && examStatus == null)) {
            return null;
        }

        return new ExamFilter(appointmentUuid, patientUuid, medicUuid, type, examStatus, page, pageSize);
    }

}
