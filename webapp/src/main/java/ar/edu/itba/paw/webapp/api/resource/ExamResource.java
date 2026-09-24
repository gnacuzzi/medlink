package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateExamCommand;
import ar.edu.itba.paw.interfaces.UpdateExamCommand;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamFilter;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.dto.CreateExamDto;
import ar.edu.itba.paw.webapp.api.dto.ExamDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateExamDto;
import javax.ws.rs.PATCH;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.Consumes;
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
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("exams")
@Controller
@Produces({VndMediaType.EXAM_V1, MediaType.APPLICATION_JSON})
public class ExamResource {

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
                             @QueryParam("page") @DefaultValue("1") final int page,
                             @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        final ExamFilter filter = buildFilter(appointmentId, patientId, medicId, type, status, page, pageSize);
        if (filter == null) {
            return ApiProblemResponses.response(400, "Invalid exam filters.", uriInfo);
        }

        final PaginatedResult<Exam> result = examService.findAll(filter, currentActor());

        final List<ExamDto> body = result.getItems().stream()
                .map(exam -> ExamDto.fromExam(exam, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<ExamDto>> entity = new GenericEntity<List<ExamDto>>(body) { };

        final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                .header("X-Total-Count", result.getTotalItems());

        final String linkHeader = buildLinkHeader(result, appointmentId, patientId, medicId, type, status, filter.getPageSize());
        if (!linkHeader.isBlank()) {
            responseBuilder.header("Link", linkHeader);
        }

        return responseBuilder.build();
    }

    @GET
    @Path("{id}")
    public Response getExam(@PathParam("id") final String id,
                    @Context final Request request) {
        final Optional<Exam> examOpt = findExam(id, currentActor());
        if (!examOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Exam not found.", uriInfo);
        }
        final EntityTag eTag = ApiCacheSupport.eTagOf(examOpt.get().getId(), examOpt.get().getUpdatedAt());
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }

        return Response.ok(ExamDto.fromExam(examOpt.get(), uriInfo))
                .tag(eTag)
                .cacheControl(ApiCacheSupport.revalidate())
                .build();
    }

    @POST
    @Consumes({VndMediaType.EXAM_V1, MediaType.APPLICATION_JSON})
    public Response createExam(@NotNull @Valid final CreateExamDto requestDto) {
        final Exam persisted = examService.create(toCreateCommand(requestDto), currentActor());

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
                               @NotNull @Valid final UpdateExamDto requestDto) {
        final UUID examId = parseUuidOrNull(id);
        if (examId == null) {
            throw new InvalidParameterException("Invalid exam id");
        }
        final Exam updated = examService.update(toUpdateCommand(examId, requestDto), currentActor());
        return Response.ok(ExamDto.fromExam(updated, uriInfo)).build();
    }

    private Optional<Exam> findExam(final String id, final AuthenticatedActor actor) {
        final UUID examId = parseUuidOrNull(id);
        return examId == null ? Optional.empty() : examService.findById(examId, actor);
    }

    private AuthenticatedActor currentActor() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        final PawUserDetails principal = (PawUserDetails) authentication.getPrincipal();
        if (principal.isMedic()) {
            return new AuthenticatedActor(principal.getRoleId(), AuthenticatedActor.Role.MEDIC);
        }
        if (principal.isPatient()) {
            return new AuthenticatedActor(principal.getRoleId(), AuthenticatedActor.Role.PATIENT);
        }
        throw new ar.edu.itba.paw.model.exceptions.ForbiddenOperationException();
    }

    private CreateExamCommand toCreateCommand(final CreateExamDto requestDto) {
        return new CreateExamCommand(
                parseUuidOrNull(requestDto.getPatientId()),
                parseUuidOrNull(requestDto.getMedicId()),
                parseUuidOrNull(requestDto.getAppointmentId()),
                requestDto.getDescription(),
                requestDto.getType(),
                parseUuidList(requestDto.getOrderFileIds(), "Invalid file id")
        );
    }

    private UpdateExamCommand toUpdateCommand(final UUID examId, final UpdateExamDto requestDto) {
        return new UpdateExamCommand(
                examId,
                parseUpdateStatus(requestDto.getStatus()),
                requestDto.getResultFileIds() == null
                        ? null
                        : parseUuidList(requestDto.getResultFileIds(), "Invalid file id"),
                requestDto.getResultComment()
        );
    }

    private List<UUID> parseUuidList(final List<String> values, final String errorMessage) {
        if (values == null) {
            return java.util.Collections.emptyList();
        }
        return values.stream().map(value -> {
            final UUID id = parseUuidOrNull(value);
            if (id == null) {
                throw new InvalidParameterException(errorMessage);
            }
            return id;
        }).collect(Collectors.toList());
    }

    private ExamStatus parseUpdateStatus(final String value) {
        if (value == null) {
            return null;
        }
        final String normalized = value.trim().toUpperCase();
        if ("RESULTS_AVAILABLE".equals(normalized)) {
            return ExamStatus.PENDING_DOCTOR;
        }
        try {
            return ExamStatus.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new InvalidParameterException("Invalid exam status");
        }
    }

    private ExamFilter buildFilter(final String appointmentId,
                                   final String patientId,
                                   final String medicId,
                                   final String type,
                                   final String status,
                                   final int page,
                                   final int pageSize) {
        final UUID appointmentUuid = parseUuidOrNull(appointmentId);
        final UUID patientUuid = parseUuidOrNull(patientId);
        final UUID medicUuid = parseUuidOrNull(medicId);
        final ExamStatus examStatus = parseStatusOrNull(status);

        if ((appointmentId != null && appointmentUuid == null)
                || (patientId != null && patientUuid == null)
                || (medicId != null && medicUuid == null)
                || (status != null && examStatus == null)) {
            return null;
        }

        return new ExamFilter(appointmentUuid, patientUuid, medicUuid, type, examStatus, page, pageSize);
    }

    private UUID parseUuidOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private ExamStatus parseStatusOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return ExamStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String buildLinkHeader(final PaginatedResult<Exam> result,
                                   final String appointmentId,
                                   final String patientId,
                                   final String medicId,
                                   final String type,
                                   final String status,
                                   final int pageSize) {
        if (result.getTotalPages() == 0) {
            return formatLink(buildCollectionUri(1, pageSize, appointmentId, patientId, medicId, type, status), "self");
        }

        final StringBuilder linkHeader = new StringBuilder();
        appendLink(linkHeader, buildCollectionUri(result.getCurrentPage(), pageSize, appointmentId, patientId, medicId, type, status), "self");
        appendLink(linkHeader, buildCollectionUri(1, pageSize, appointmentId, patientId, medicId, type, status), "first");
        if (result.hasPrevious()) {
            appendLink(linkHeader, buildCollectionUri(result.getPreviousPage(), pageSize, appointmentId, patientId, medicId, type, status), "prev");
        }
        if (result.hasNext()) {
            appendLink(linkHeader, buildCollectionUri(result.getNextPage(), pageSize, appointmentId, patientId, medicId, type, status), "next");
        }
        appendLink(linkHeader, buildCollectionUri(result.getTotalPages(), pageSize, appointmentId, patientId, medicId, type, status), "last");
        return linkHeader.toString();
    }

    private URI buildCollectionUri(final int page,
                                   final int pageSize,
                                   final String appointmentId,
                                   final String patientId,
                                   final String medicId,
                                   final String type,
                                   final String status) {
        final UriBuilder builder = uriInfo.getBaseUriBuilder()
                .path("exams")
                .queryParam("page", page)
                .queryParam("pageSize", pageSize);
        if (appointmentId != null && !appointmentId.trim().isEmpty()) {
            builder.queryParam("appointmentId", appointmentId);
        }
        if (patientId != null && !patientId.trim().isEmpty()) {
            builder.queryParam("patientId", patientId);
        }
        if (medicId != null && !medicId.trim().isEmpty()) {
            builder.queryParam("medicId", medicId);
        }
        if (type != null && !type.trim().isEmpty()) {
            builder.queryParam("type", type);
        }
        if (status != null && !status.trim().isEmpty()) {
            builder.queryParam("status", status);
        }
        return builder.build();
    }

    private void appendLink(final StringBuilder builder, final URI uri, final String rel) {
        if (builder.length() > 0) {
            builder.append(", ");
        }
        builder.append(formatLink(uri, rel));
    }

    private String formatLink(final URI uri, final String rel) {
        return "<" + uri + ">; rel=\"" + rel + "\"";
    }
}
