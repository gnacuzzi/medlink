package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamFilter;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateExamDto;
import ar.edu.itba.paw.webapp.api.dto.ExamDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateExamDto;
import ar.edu.itba.paw.webapp.api.http.PATCH;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.validation.Valid;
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
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("exams")
@Controller
@Produces(MediaType.APPLICATION_JSON)
public class ExamResource {

    private final ExamService examService;
    private final FileService fileService;
    private final MedicService medicService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    @Context
    private UriInfo uriInfo;

    public ExamResource(final ExamService examService,
                        final FileService fileService,
                        final MedicService medicService,
                        final PatientService patientService,
                        final AppointmentService appointmentService) {
        this.examService = examService;
        this.fileService = fileService;
        this.medicService = medicService;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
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
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final PaginatedResult<Exam> result = examService.findAll(filter);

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
    public Response getExam(@PathParam("id") final String id) {
        final Optional<Exam> examOpt = findExam(id);
        if (!examOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(ExamDto.fromExam(examOpt.get(), uriInfo)).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createExam(@Valid final CreateExamDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        if (!principal.isMedic()) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final Medic currentMedic = medicService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new InvalidParameterException("Medic not found"));
        final UUID appointmentId = parseUuidOrNull(requestDto.getAppointmentId());
        final UUID patientId = parseUuidOrNull(requestDto.getPatientId());
        final UUID medicId = parseUuidOrNull(requestDto.getMedicId());

        if (requestDto.getAppointmentId() != null && appointmentId == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        if (requestDto.getPatientId() != null && patientId == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        if (requestDto.getMedicId() != null && medicId == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        if (medicId != null && !currentMedic.getId().equals(medicId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final UUID effectiveMedicId = currentMedic.getId();
        final UUID effectivePatientId;

        if (appointmentId != null) {
            final Appointment appointment = appointmentService.findById(appointmentId)
                    .orElseThrow(() -> new InvalidParameterException("Appointment not found"));

            if (!appointmentService.isOwnedByMedicUsername(appointmentId, principal.getUsername())) {
                return Response.status(Response.Status.FORBIDDEN).build();
            }

            if (patientId != null && !appointment.getPatient().getId().equals(patientId)) {
                throw new ConflictException("Patient does not match appointment");
            }

            if (!appointment.getMedic().getId().equals(effectiveMedicId)) {
                throw new ConflictException("Medic does not match appointment");
            }

            effectivePatientId = appointment.getPatient().getId();
        } else {
            if (patientId == null) {
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            effectivePatientId = patientService.findById(patientId)
                    .orElseThrow(() -> new InvalidParameterException("Patient not found"))
                    .getId();
        }

        final List<File> orderFiles = resolveFiles(requestDto.getOrderFileIds());
        final Exam created = examService.create(
                effectivePatientId,
                effectiveMedicId,
                requestDto.getDescription().trim(),
                requestDto.getType().trim(),
                orderFiles,
                appointmentId
        );

        final Exam persisted = examService.findById(created.getId())
                .orElseThrow(() -> new InvalidParameterException("Exam not found"));

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("exams")
                        .path(persisted.getId().toString())
                        .build())
                .entity(ExamDto.fromExam(persisted, uriInfo))
                .build();
    }

    @PATCH
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateExam(@PathParam("id") final String id,
                               @Valid final UpdateExamDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        final UUID examId = parseUuidOrNull(id);
        if (examId == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final Exam existing = examService.findById(examId)
                .orElseThrow(() -> new InvalidParameterException("Exam not found"));

        if (principal.isPatient()) {
            if (requestDto.getResultComment() != null || requestDto.getStatus() != null) {
                return Response.status(Response.Status.FORBIDDEN).build();
            }
            syncResultFiles(existing, requestDto.getResultFileIds());
        } else if (principal.isMedic()) {
            if (requestDto.getResultFileIds() != null) {
                return Response.status(Response.Status.FORBIDDEN).build();
            }

            if (requestDto.getStatus() != null && parseApiStatusOrNull(requestDto.getStatus()) == null) {
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            final String resultComment = trimToNull(requestDto.getResultComment());
            examService.update(examId, existing.getDescription(), existing.getType(), resultComment);
        } else {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final Exam updated = examService.findById(examId)
                .orElseThrow(() -> new InvalidParameterException("Exam not found"));
        return Response.ok(ExamDto.fromExam(updated, uriInfo)).build();
    }

    private Optional<Exam> findExam(final String id) {
        final UUID examId = parseUuidOrNull(id);
        return examId == null ? Optional.empty() : examService.findById(examId);
    }

    private PawUserDetails requirePrincipal(final Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        return (PawUserDetails) authentication.getPrincipal();
    }

    private List<File> resolveFiles(final List<String> fileIds) {
        final List<File> files = new ArrayList<>();
        if (fileIds == null) {
            return files;
        }

        for (final String fileIdValue : fileIds) {
            final UUID fileId = parseUuidOrNull(fileIdValue);
            if (fileId == null) {
                throw new InvalidParameterException("Invalid file id");
            }

            final File file = fileService.findById(fileId)
                    .orElseThrow(() -> new InvalidParameterException("File not found"));
            files.add(new File(file.getFilename(), file.getFile()));
        }

        return files;
    }

    private void syncResultFiles(final Exam exam, final List<String> desiredFileIds) {
        if (desiredFileIds == null) {
            return;
        }

        final Set<UUID> desiredIds = desiredFileIds.stream()
                .map(this::parseUuidOrNull)
                .collect(Collectors.toSet());
        if (desiredIds.contains(null)) {
            throw new InvalidParameterException("Invalid file id");
        }

        final List<File> existingFiles = exam.getResultFiles() == null ? java.util.Collections.emptyList() : exam.getResultFiles();
        final Set<UUID> existingIds = existingFiles.stream()
                .map(File::getId)
                .collect(Collectors.toSet());

        for (final File existingFile : existingFiles) {
            if (!desiredIds.contains(existingFile.getId())) {
                examService.removeResultFile(exam.getId(), existingFile.getId());
            }
        }

        final List<File> newFiles = new ArrayList<>();
        for (final UUID desiredId : desiredIds) {
            if (!existingIds.contains(desiredId)) {
                final File file = fileService.findById(desiredId)
                        .orElseThrow(() -> new InvalidParameterException("File not found"));
                newFiles.add(new File(file.getFilename(), file.getFile()));
            }
        }

        if (!newFiles.isEmpty()) {
            examService.addResultFiles(exam.getId(), newFiles);
        }
    }

    private ExamStatus parseApiStatusOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        final String normalized = value.trim().toUpperCase();
        if ("RESULTS_AVAILABLE".equals(normalized)) {
            return ExamStatus.PENDING_DOCTOR;
        }

        try {
            return ExamStatus.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return null;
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

    private String trimToNull(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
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
