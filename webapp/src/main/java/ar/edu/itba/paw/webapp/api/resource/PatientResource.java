package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.CreatePatientCommand;
import ar.edu.itba.paw.interfaces.UpdatePatientCommand;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientFilter;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiCollectionResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiParameters;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.dto.CreatePatientDto;
import ar.edu.itba.paw.webapp.api.dto.PatientDto;
import ar.edu.itba.paw.webapp.api.dto.PatientSummaryDto;
import ar.edu.itba.paw.webapp.api.dto.PatientStatsDto;
import ar.edu.itba.paw.webapp.api.dto.UpdatePatientDto;
import ar.edu.itba.paw.webapp.auth.ApiSecurityContext;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Controller;

import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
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
import javax.ws.rs.core.UriInfo;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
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
                                @QueryParam("name") final String name,
                                @QueryParam("affiliateNumber") final String affiliateNumber,
                                @QueryParam("idNumber") final String idNumber,
                                @QueryParam("coverageName") final String coverageName,
                                @QueryParam("page") @DefaultValue(PaginationConstants.DEFAULT_PAGE_PARAM) final int page,
                                @QueryParam("pageSize") @DefaultValue(PaginationConstants.DEFAULT_PAGE_SIZE_PARAM) final int pageSize) {
        final PatientFilter filter = buildFilter(medicId, name, affiliateNumber, idNumber, coverageName, page, pageSize);
        if (filter == null) {
            return ApiProblemResponses.response(400, "Invalid patient filters.", uriInfo);
        }

        final PaginatedResult<Patient> result = filter.getMedicId() == null
                ? patientService.findAll(filter)
                : appointmentService.findPatientsByMedic(
                        filter.getMedicId(),
                        filter.getName(),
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

        return ApiCollectionResponses.paginated(entity, result, uriInfo);
    }

    @GET
    @Path("{id}")
    public Response getPatient(@PathParam("id") final String id,
                    @Context final Request request) {
        final Optional<Patient> patientOpt = findPatient(id);

        if (!patientOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Patient not found.", uriInfo);
        }

        final Patient patient = patientOpt.get();
        final PatientDto detail = canViewSensitiveData(patient.getId()) ? PatientDto.fromPatient(patient, uriInfo) : null;
        final EntityTag eTag = detail == null
                ? ApiCacheSupport.eTagOf(patient.getId(), patient.getUpdatedAt(), "summary")
                : detail.entityTag(patient.getUpdatedAt());
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }

        final Object body = detail == null ? PatientSummaryDto.fromPatient(patient, uriInfo) : detail;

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
                                  @NotNull @Valid final UpdatePatientDto requestDto,
                                  @HeaderParam("If-Match") final String ifMatch) {
        final UUID patientId = ApiParameters.requiredUuid(id, "Invalid patient id");
        final Patient updated = patientService.update(toUpdateCommand(patientId, requestDto), ApiSecurityContext.patientActor(),
                ApiCacheSupport.requireIfMatch(ifMatch,
                        patient -> PatientDto.fromPatient(patient, uriInfo).entityTag(patient.getUpdatedAt())));
        final PatientDto detail = PatientDto.fromPatient(updated, uriInfo);
        return Response.ok(detail).tag(detail.entityTag(updated.getUpdatedAt())).build();
    }

    @GET
    @Path("{id}/stats")
    public Response getPatientStats(@PathParam("id") final String id) {
        final UUID patientId = ApiParameters.requiredUuid(id, "Invalid patient id");
        return Response.ok(PatientStatsDto.fromStats(id, patientService.getStats(patientId), uriInfo)).build();
    }

    private Optional<Patient> findPatient(final String id) {
        final UUID patientId = ApiParameters.optionalUuid(id);
        if (patientId == null) {
            return Optional.empty();
        }
        return patientService.findById(patientId);
    }

    private boolean canViewSensitiveData(final UUID patientId) {
        final PawUserDetails principal = ApiSecurityContext.principalOrNull();
        if (principal == null) {
            return false;
        }
        if (principal.isPatient()) {
            return principal.getRoleId().equals(patientId);
        }
        return principal.isMedic()
                && (appointmentService.hasAppointmentWithMedic(patientId, principal.getUsername())
                || examService.hasExamWithMedic(patientId, principal.getUsername()));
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
                                      final String name,
                                      final String affiliateNumber,
                                      final String idNumber,
                                      final String coverageName,
                                      final int page,
                                      final int pageSize) {
        final UUID medicUuid = ApiParameters.optionalUuid(medicId);
        if (medicId != null && medicUuid == null) {
            return null;
        }
        return new PatientFilter(medicUuid, name, affiliateNumber, idNumber, coverageName, page, pageSize);
    }

}
