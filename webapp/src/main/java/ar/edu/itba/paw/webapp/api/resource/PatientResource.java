package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.ProfileService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientFilter;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreatePatientDto;
import ar.edu.itba.paw.webapp.api.dto.PatientDto;
import ar.edu.itba.paw.webapp.api.dto.PatientStatsDto;
import ar.edu.itba.paw.webapp.api.dto.UpdatePatientDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.validation.Valid;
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
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("patients")
@Controller
@Produces(MediaType.APPLICATION_JSON)
public class PatientResource {

    private final PatientService patientService;
    private final ProfileService profileService;
    private final AppointmentService appointmentService;
    private final ExamService examService;
    private final PrescriptionService prescriptionService;

    @Context
    private UriInfo uriInfo;

    public PatientResource(final PatientService patientService,
                           final ProfileService profileService,
                           final AppointmentService appointmentService,
                           final ExamService examService,
                           final PrescriptionService prescriptionService) {
        this.patientService = patientService;
        this.profileService = profileService;
        this.appointmentService = appointmentService;
        this.examService = examService;
        this.prescriptionService = prescriptionService;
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
    public Response getPatient(@PathParam("id") final String id) {
        final Optional<Patient> patientOpt = findPatient(id);

        if (!patientOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(PatientDto.fromPatient(patientOpt.get(), uriInfo)).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createPatient(@Valid final CreatePatientDto requestDto) {
        final LocalDate dateOfBirth = parseDateOrNull(requestDto.getDateOfBirth());
        if (dateOfBirth == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final Patient created = patientService.createOrUpdatePatient(
                requestDto.getIdNumber().trim(),
                requestDto.getFirstName().trim(),
                requestDto.getLastName().trim(),
                dateOfBirth,
                requestDto.getEmail().trim(),
                requestDto.getMobile().trim(),
                requestDto.getCoverageName().trim(),
                requestDto.getCoveragePlan().trim(),
                requestDto.getAffiliateNumber().trim(),
                requestDto.getPassword(),
                "es"
        );

        final Patient persisted = patientService.findById(created.getId())
                .orElseThrow(() -> new InvalidParameterException("Patient not found"));

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("patients")
                        .path(persisted.getId().toString())
                        .build())
                .entity(PatientDto.fromPatient(persisted, uriInfo))
                .build();
    }

    @PATCH
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updatePatient(@PathParam("id") final String id,
                                  @Valid final UpdatePatientDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        if (!principal.isPatient()) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final UUID patientId = parseUuidOrNull(id);
        if (patientId == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final Optional<Patient> existingOpt = patientService.findById(patientId);
        if (!existingOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        final Patient ownPatient = patientService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new InvalidParameterException("Patient not found"));
        if (!ownPatient.getId().equals(patientId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final Patient existing = existingOpt.get();
        final String firstName = coalesceTrimmed(requestDto.getFirstName(), existing.getFirstName());
        final String lastName = coalesceTrimmed(requestDto.getLastName(), existing.getLastName());
        final String email = coalesceTrimmed(requestDto.getEmail(), existing.getEmail());
        final String mobile = coalesceTrimmed(requestDto.getMobile(), existing.getMobile());
        final String locale = coalesceTrimmed(requestDto.getLocale(), existing.getUser() != null ? existing.getUser().getLocale() : "es");
        final String coverageName = coalesceTrimmed(requestDto.getCoverageName(), existing.getCoverageName());
        final String coveragePlan = coalesceTrimmed(requestDto.getCoveragePlan(), existing.getCoveragePlan());
        final String affiliateNumber = coalesceTrimmed(requestDto.getAffiliateNumber(), existing.getAffiliateNumber());

        profileService.updatePatientProfile(
                patientId,
                existing.getUser().getId(),
                firstName,
                lastName,
                existing.getDateOfBirth(),
                email,
                mobile,
                locale,
                coverageName,
                coveragePlan,
                affiliateNumber
        );

        final Patient updated = patientService.findById(patientId)
                .orElseThrow(() -> new InvalidParameterException("Patient not found"));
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

    private LocalDate parseDateOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private String coalesceTrimmed(final String candidate, final String fallback) {
        final String trimmed = trimToNull(candidate);
        return trimmed != null ? trimmed : fallback;
    }

    private String trimToNull(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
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
