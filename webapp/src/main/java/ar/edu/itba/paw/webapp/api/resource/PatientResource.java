package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreatePatientCommand;
import ar.edu.itba.paw.interfaces.UpdatePatientCommand;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientFilter;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.dto.CreatePatientDto;
import ar.edu.itba.paw.webapp.api.dto.PatientDto;
import ar.edu.itba.paw.webapp.api.dto.PatientSummaryDto;
import ar.edu.itba.paw.webapp.api.dto.PatientStatsDto;
import ar.edu.itba.paw.webapp.api.dto.UpdatePatientDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PATCH;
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

@Path("patients")
@Controller
@Produces({VndMediaType.PATIENT_V1, MediaType.APPLICATION_JSON})
public class PatientResource {

    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final ExamService examService;

    @Context
    private UriInfo uriInfo;

    public PatientResource(final PatientService patientService,
                           final AppointmentService appointmentService,
                           final ExamService examService) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.examService = examService;
    }

    @GET
    public Response getPatients(@QueryParam("medicId") final String medicId,
                                @QueryParam("affiliateNumber") final String affiliateNumber,
                                @QueryParam("idNumber") final String idNumber,
                                @QueryParam("coverageName") final String coverageName,
                                @QueryParam("page") @DefaultValue("1") final int page,
                                @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        final PatientFilter filter = buildFilter(medicId, affiliateNumber, idNumber, coverageName, page, pageSize);
        if (filter == null) {
            return ApiProblemResponses.response(400, "Invalid patient filters.", uriInfo);
        }

        final PaginatedResult<Patient> result = filter.getMedicId() == null
                ? patientService.findAll(filter)
                : appointmentService.findPatientsByMedic(
                        filter.getMedicId(),
                        filter.getAffiliateNumber(),
                        filter.getIdNumber(),
                        filter.getCoverageName(),
                        null,
                        filter.getPage(),
                        filter.getPageSize()
                );

        final List<PatientSummaryDto> body = result.getItems().stream()
                .map(patient -> PatientSummaryDto.fromPatient(patient, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<PatientSummaryDto>> entity = new GenericEntity<List<PatientSummaryDto>>(body) { };

        final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                .header("X-Total-Count", result.getTotalItems());

        final String linkHeader = buildLinkHeader(result, medicId, affiliateNumber, idNumber, coverageName, filter.getPageSize());
        if (!linkHeader.isBlank()) {
            responseBuilder.header("Link", linkHeader);
        }

        return responseBuilder.build();
    }

    @GET
    @Path("{id}")
    public Response getPatient(@PathParam("id") final String id,
                    @Context final Request request) {
        final Optional<Patient> patientOpt = findPatient(id);

        if (!patientOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Patient not found.", uriInfo);
        }

        final boolean canViewSensitiveData = canViewSensitiveData(patientOpt.get().getId());
        final EntityTag eTag = ApiCacheSupport.eTagOf(patientOpt.get().getId(), patientOpt.get().getUpdatedAt(),
                canViewSensitiveData ? "detail" : "summary");
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }

        final Object body = canViewSensitiveData
                ? PatientDto.fromPatient(patientOpt.get(), uriInfo)
                : PatientSummaryDto.fromPatient(patientOpt.get(), uriInfo);

        return Response.ok(body)
                .tag(eTag)
                .cacheControl(ApiCacheSupport.revalidate())
                .build();
    }

    @POST
    @Consumes({VndMediaType.PATIENT_V1, MediaType.APPLICATION_JSON})
    public Response createPatient(@NotNull @Valid final CreatePatientDto requestDto) {
        final Patient persisted = patientService.create(toCreateCommand(requestDto));

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("patients")
                        .path(persisted.getId().toString())
                        .build())
                .entity(PatientDto.fromPatient(persisted, uriInfo))
                .build();
    }

    @PATCH
    @Path("{id}")
    @Consumes({VndMediaType.PATIENT_V1, MediaType.APPLICATION_JSON})
    public Response updatePatient(@PathParam("id") final String id,
                                  @NotNull @Valid final UpdatePatientDto requestDto) {
        final UUID patientId = parseUuidOrNull(id);
        if (patientId == null) {
            throw new InvalidParameterException("Invalid patient id");
        }
        final Patient updated = patientService.update(toUpdateCommand(patientId, requestDto), currentActor());
        return Response.ok(PatientDto.fromPatient(updated, uriInfo)).build();
    }

    @GET
    @Path("{id}/stats")
    public Response getPatientStats(@PathParam("id") final String id) {
        final UUID patientId = parseUuidOrNull(id);
        if (patientId == null) {
            throw new InvalidParameterException("Invalid patient id");
        }
        return Response.ok(PatientStatsDto.fromStats(id, patientService.getStats(patientId), uriInfo)).build();
    }

    private Optional<Patient> findPatient(final String id) {
        final UUID patientId = parseUuidOrNull(id);
        if (patientId == null) {
            return Optional.empty();
        }
        return patientService.findById(patientId);
    }

    private boolean canViewSensitiveData(final UUID patientId) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            return false;
        }

        final PawUserDetails principal = (PawUserDetails) authentication.getPrincipal();
        if (principal.isPatient()) {
            return principal.getRoleId().equals(patientId);
        }
        return principal.isMedic()
                && (appointmentService.hasAppointmentWithMedic(patientId, principal.getUsername())
                || examService.hasExamWithMedic(patientId, principal.getUsername()));
    }

    private AuthenticatedActor currentActor() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        final PawUserDetails principal = (PawUserDetails) authentication.getPrincipal();
        if (!principal.isPatient()) {
            throw new ar.edu.itba.paw.model.exceptions.ForbiddenOperationException();
        }
        return new AuthenticatedActor(principal.getRoleId(), AuthenticatedActor.Role.PATIENT);
    }

    private CreatePatientCommand toCreateCommand(final CreatePatientDto dto) {
        return new CreatePatientCommand(dto.getIdNumber(), dto.getFirstName(), dto.getLastName(), dto.getDateOfBirth(),
                dto.getEmail(), dto.getMobile(), dto.getCoverageName(), dto.getCoveragePlan(),
                dto.getAffiliateNumber(), dto.getPassword(), "es");
    }

    private UpdatePatientCommand toUpdateCommand(final UUID patientId, final UpdatePatientDto dto) {
        return new UpdatePatientCommand(patientId, dto.getFirstName(), dto.getLastName(), dto.getEmail(),
                dto.getMobile(), dto.getLocale(), dto.getCoverageName(), dto.getCoveragePlan(),
                dto.getAffiliateNumber());
    }

    private PatientFilter buildFilter(final String medicId,
                                      final String affiliateNumber,
                                      final String idNumber,
                                      final String coverageName,
                                      final int page,
                                      final int pageSize) {
        final UUID medicUuid = parseUuidOrNull(medicId);
        if (medicId != null && medicUuid == null) {
            return null;
        }
        return new PatientFilter(medicUuid, affiliateNumber, idNumber, coverageName, page, pageSize);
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

    private String buildLinkHeader(final PaginatedResult<Patient> result,
                                   final String medicId,
                                   final String affiliateNumber,
                                   final String idNumber,
                                   final String coverageName,
                                   final int pageSize) {
        if (result.getTotalPages() == 0) {
            return formatLink(buildCollectionUri(1, pageSize, medicId, affiliateNumber, idNumber, coverageName), "self");
        }

        final StringBuilder linkHeader = new StringBuilder();
        appendLink(linkHeader, buildCollectionUri(result.getCurrentPage(), pageSize, medicId, affiliateNumber, idNumber, coverageName), "self");
        appendLink(linkHeader, buildCollectionUri(1, pageSize, medicId, affiliateNumber, idNumber, coverageName), "first");

        if (result.hasPrevious()) {
            appendLink(linkHeader, buildCollectionUri(result.getPreviousPage(), pageSize, medicId, affiliateNumber, idNumber, coverageName), "prev");
        }

        if (result.hasNext()) {
            appendLink(linkHeader, buildCollectionUri(result.getNextPage(), pageSize, medicId, affiliateNumber, idNumber, coverageName), "next");
        }

        appendLink(linkHeader, buildCollectionUri(result.getTotalPages(), pageSize, medicId, affiliateNumber, idNumber, coverageName), "last");
        return linkHeader.toString();
    }

    private URI buildCollectionUri(final int page,
                                   final int pageSize,
                                   final String medicId,
                                   final String affiliateNumber,
                                   final String idNumber,
                                   final String coverageName) {
        final UriBuilder builder = uriInfo.getBaseUriBuilder()
                .path("patients")
                .queryParam("page", page)
                .queryParam("pageSize", pageSize);

        if (medicId != null && !medicId.trim().isEmpty()) {
            builder.queryParam("medicId", medicId);
        }
        if (affiliateNumber != null && !affiliateNumber.trim().isEmpty()) {
            builder.queryParam("affiliateNumber", affiliateNumber);
        }
        if (idNumber != null && !idNumber.trim().isEmpty()) {
            builder.queryParam("idNumber", idNumber);
        }
        if (coverageName != null && !coverageName.trim().isEmpty()) {
            builder.queryParam("coverageName", coverageName);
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
