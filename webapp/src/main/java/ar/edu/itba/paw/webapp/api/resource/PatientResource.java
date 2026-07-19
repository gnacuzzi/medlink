package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientFilter;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.handler.CreatePatientHandler;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.handler.UpdatePatientHandler;
import ar.edu.itba.paw.webapp.api.dto.CreatePatientDto;
import ar.edu.itba.paw.webapp.api.dto.PatientDto;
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
    private final PrescriptionService prescriptionService;
    private final CreatePatientHandler createPatientHandler;
    private final UpdatePatientHandler updatePatientHandler;

    @Context
    private UriInfo uriInfo;

    public PatientResource(final PatientService patientService,
                           final AppointmentService appointmentService,
                           final ExamService examService,
                           final PrescriptionService prescriptionService,
                           final CreatePatientHandler createPatientHandler,
                           final UpdatePatientHandler updatePatientHandler) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.examService = examService;
        this.prescriptionService = prescriptionService;
        this.createPatientHandler = createPatientHandler;
        this.updatePatientHandler = updatePatientHandler;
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
            return Response.status(Response.Status.BAD_REQUEST).build();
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

        final List<PatientDto> body = result.getItems().stream()
                .map(patient -> PatientDto.fromPatient(patient, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<PatientDto>> entity = new GenericEntity<List<PatientDto>>(body) { };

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
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        final EntityTag eTag = ApiCacheSupport.eTagOf(patientOpt.get().getId(), patientOpt.get().getUpdatedAt());
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }

        return Response.ok(PatientDto.fromPatient(patientOpt.get(), uriInfo))
                .tag(eTag)
                .cacheControl(ApiCacheSupport.revalidate())
                .build();
    }

    @POST
    @Consumes({VndMediaType.PATIENT_V1, MediaType.APPLICATION_JSON})
    public Response createPatient(final CreatePatientDto requestDto) {
        final Patient persisted = createPatientHandler.handle(requestDto);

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
                                  final UpdatePatientDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        final Patient updated;
        try {
            updated = updatePatientHandler.handle(id, requestDto, principal);
        } catch (UpdatePatientHandler.ForbiddenOperationException e) {
            return Response.status(Response.Status.FORBIDDEN).build();
        } catch (UpdatePatientHandler.PatientNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(PatientDto.fromPatient(updated, uriInfo)).build();
    }

    @GET
    @Path("{id}/stats")
    public Response getPatientStats(@PathParam("id") final String id) {
        final Optional<Patient> patientOpt = findPatient(id);

        if (!patientOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        final Patient patient = patientOpt.get();
        final long uniqueMedicsCount = appointmentService.countUniqueMedicsByPatient(patient.getId());
        final long upcomingAppointmentsCount = appointmentService.countPendingAppointmentsByPatient(patient.getId());
        final long pendingExamsCount = examService.countPendingExamsByPatient(patient.getId());
        final long activePrescriptionsCount = prescriptionService
                .findAll(null, patient.getId(), false, 1, 1, null)
                .getTotalItems();

        return Response.ok(PatientStatsDto.of(
                patient.getId().toString(),
                uniqueMedicsCount,
                upcomingAppointmentsCount,
                pendingExamsCount,
                activePrescriptionsCount,
                uriInfo
        )).build();
    }

    private Optional<Patient> findPatient(final String id) {
        final UUID patientId = parseUuidOrNull(id);
        if (patientId == null) {
            return Optional.empty();
        }
        return patientService.findById(patientId);
    }

    private PawUserDetails requirePrincipal(final Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        return (PawUserDetails) authentication.getPrincipal();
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
