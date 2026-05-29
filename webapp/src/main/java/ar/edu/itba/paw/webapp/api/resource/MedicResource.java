package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.ProfileService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.MedicFilter;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateMedicDto;
import ar.edu.itba.paw.webapp.api.dto.MedicDto;
import ar.edu.itba.paw.webapp.api.dto.MedicStatsDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateMedicDto;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;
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
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("medics")
@Controller
@Produces(MediaType.APPLICATION_JSON)
public class MedicResource {

    private final MedicService medicService;
    private final ProfileService profileService;
    private final AppointmentService appointmentService;
    private final ExamService examService;
    private final RequestPrescriptionService requestPrescriptionService;

    @Context
    private UriInfo uriInfo;

    public MedicResource(final MedicService medicService,
                         final ProfileService profileService,
                         final AppointmentService appointmentService,
                         final ExamService examService,
                         final RequestPrescriptionService requestPrescriptionService) {
        this.medicService = medicService;
        this.profileService = profileService;
        this.appointmentService = appointmentService;
        this.examService = examService;
        this.requestPrescriptionService = requestPrescriptionService;
    }

    @GET
    public Response getMedics(@QueryParam("patientId") final String patientId,
                              @QueryParam("specialty") final String specialty,
                              @QueryParam("licenseNumber") final String licenseNumber,
                              @QueryParam("page") @DefaultValue("1") final int page,
                              @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        final MedicFilter filter = buildFilter(patientId, specialty, licenseNumber, page, pageSize);
        if (filter == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final PaginatedResult<Medic> result = filter.getPatientId() == null
                ? medicService.findAll(filter)
                : appointmentService.findMedicsByPatient(
                        filter.getPatientId(),
                        filter.getSpecialty(),
                        filter.getLicenseNumber(),
                        filter.getPage(),
                        filter.getPageSize()
                );

        final List<MedicDto> body = result.getItems().stream()
                .map(medic -> MedicDto.fromMedic(medic, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<MedicDto>> entity = new GenericEntity<List<MedicDto>>(body) { };

        final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                .header("X-Total-Count", result.getTotalItems());

        final String linkHeader = buildLinkHeader(result, patientId, specialty, licenseNumber, filter.getPageSize());
        if (!linkHeader.isBlank()) {
            responseBuilder.header("Link", linkHeader);
        }

        return responseBuilder.build();
    }

    @GET
    @Path("{id}")
    public Response getMedic(@PathParam("id") final String id) {
        final Optional<Medic> medicOpt = findMedic(id);

        if (!medicOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(MedicDto.fromMedic(medicOpt.get(), uriInfo)).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createMedic(@Valid final CreateMedicDto requestDto) {
        final LocalDate dateOfBirth = parseDateOrNull(requestDto.getDateOfBirth());
        if (dateOfBirth == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final Medic created = medicService.createOrUpdateMedic(
                requestDto.getIdNumber().trim(),
                requestDto.getFirstName().trim(),
                requestDto.getLastName().trim(),
                dateOfBirth,
                requestDto.getEmail().trim(),
                requestDto.getMobile().trim(),
                requestDto.getLicenseNumber().trim(),
                requestDto.getSpecialty().trim(),
                requestDto.getPassword(),
                "es",
                trimToNull(requestDto.getName()) != null ? requestDto.getName().trim() : requestDto.getFirstName().trim(),
                requestDto.getAddress().trim(),
                requestDto.getCity().trim(),
                requestDto.getPostalCode().trim(),
                requestDto.getCountry().trim()
        );

        if (requestDto.getAppointmentDurationMinutes() != null) {
            final LocalTime appointmentDuration = parseDurationOrNull(requestDto.getAppointmentDurationMinutes());
            if (appointmentDuration == null) {
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            //todo: revisar si esto es correcto
            medicService.updateOfficeData(
                    created.getId(),
                    created.getName(),
                    created.getAddress(),
                    created.getCity(),
                    created.getPostalCode(),
                    created.getCountry(),
                    appointmentDuration
            );
        }

        final Medic persisted = medicService.findById(created.getId())
                .orElseThrow(() -> new InvalidParameterException("Medic not found"));

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("medics")
                        .path(persisted.getId().toString())
                        .build())
                .entity(MedicDto.fromMedic(persisted, uriInfo))
                .build();
    }

    @PATCH
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateMedic(@PathParam("id") final String id,
                                @Valid final UpdateMedicDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        if (!principal.isMedic()) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final UUID medicId = parseUuidOrNull(id);
        if (medicId == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final Optional<Medic> existingOpt = medicService.findById(medicId);
        if (!existingOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        final Medic ownMedic = medicService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new InvalidParameterException("Medic not found"));
        if (!ownMedic.getId().equals(medicId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final Medic existing = existingOpt.get();
        final String firstName = coalesceTrimmed(requestDto.getFirstName(), existing.getFirstName());
        final String lastName = coalesceTrimmed(requestDto.getLastName(), existing.getLastName());
        final String email = coalesceTrimmed(requestDto.getEmail(), existing.getEmail());
        final String mobile = coalesceTrimmed(requestDto.getMobile(), existing.getMobile());
        final String locale = coalesceTrimmed(requestDto.getLocale(), existing.getUser() != null ? existing.getUser().getLocale() : "es");
        final String specialty = coalesceTrimmed(requestDto.getSpecialty(), existing.getSpecialty());
        final String licenseNumber = coalesceTrimmed(requestDto.getLicenseNumber(), existing.getLicenseNumber());
        final String name = coalesceTrimmed(requestDto.getName(), existing.getName());
        final String address = coalesceTrimmed(requestDto.getAddress(), existing.getAddress());
        final String city = coalesceTrimmed(requestDto.getCity(), existing.getCity());
        final String postalCode = coalesceTrimmed(requestDto.getPostalCode(), existing.getPostalCode());
        final String country = coalesceTrimmed(requestDto.getCountry(), existing.getCountry());
        final LocalTime appointmentDuration = requestDto.getAppointmentDurationMinutes() == null
                ? existing.getAppointmentDuration()
                : parseDurationOrNull(requestDto.getAppointmentDurationMinutes());

        if (appointmentDuration == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        profileService.updateMedicProfile(
                medicId,
                existing.getUser().getId(),
                firstName,
                lastName,
                existing.getDateOfBirth(),
                email,
                mobile,
                locale,
                licenseNumber,
                specialty,
                address,
                city,
                postalCode,
                country,
                appointmentDuration
        );
        medicService.updateOfficeData(medicId, name, address, city, postalCode, country, appointmentDuration);

        final Medic updated = medicService.findById(medicId)
                .orElseThrow(() -> new InvalidParameterException("Medic not found"));
        return Response.ok(MedicDto.fromMedic(updated, uriInfo)).build();
    }

    @GET
    @Path("{id}/stats")
    public Response getMedicStats(@PathParam("id") final String id) {
        final Optional<Medic> medicOpt = findMedic(id);

        if (!medicOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        final Medic medic = medicOpt.get();
        final long uniquePatientsCount = appointmentService.countUniquePatientsByMedic(medic.getId());
        final long upcomingAppointmentsCount = appointmentService.countPendingAppointmentsByMedic(medic.getId());
        final long pendingExamsCount = examService.countPendingExamsByMedic(medic.getId());
        final long pendingPrescriptionRequestsCount = requestPrescriptionService.countRequests(
                null,
                medic.getId(),
                RequestPrescriptionStatus.PENDING
        );

        return Response.ok(MedicStatsDto.of(
                medic.getId().toString(),
                uniquePatientsCount,
                upcomingAppointmentsCount,
                pendingExamsCount,
                pendingPrescriptionRequestsCount,
                uriInfo
        )).build();
    }

    private Optional<Medic> findMedic(final String id) {
        final UUID medicId = parseUuidOrNull(id);
        if (medicId == null) {
            return Optional.empty();
        }
        return medicService.findById(medicId);
    }

    private PawUserDetails requirePrincipal(final Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        return (PawUserDetails) authentication.getPrincipal();
    }

    private MedicFilter buildFilter(final String patientId,
                                    final String specialty,
                                    final String licenseNumber,
                                    final int page,
                                    final int pageSize) {
        final UUID patientUuid = parseUuidOrNull(patientId);
        if (patientId != null && patientUuid == null) {
            return null;
        }
        return new MedicFilter(patientUuid, specialty, licenseNumber, page, pageSize);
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

    private LocalTime parseDurationOrNull(final Integer minutes) {
        if (minutes == null || minutes <= 0 || minutes >= 24 * 60) {
            return null;
        }
        return LocalTime.of(minutes / 60, minutes % 60);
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

    private String buildLinkHeader(final PaginatedResult<Medic> result,
                                   final String patientId,
                                   final String specialty,
                                   final String licenseNumber,
                                   final int pageSize) {
        if (result.getTotalPages() == 0) {
            return formatLink(buildCollectionUri(1, pageSize, patientId, specialty, licenseNumber), "self");
        }

        final StringBuilder linkHeader = new StringBuilder();
        appendLink(linkHeader, buildCollectionUri(result.getCurrentPage(), pageSize, patientId, specialty, licenseNumber), "self");
        appendLink(linkHeader, buildCollectionUri(1, pageSize, patientId, specialty, licenseNumber), "first");

        if (result.hasPrevious()) {
            appendLink(linkHeader, buildCollectionUri(result.getPreviousPage(), pageSize, patientId, specialty, licenseNumber), "prev");
        }

        if (result.hasNext()) {
            appendLink(linkHeader, buildCollectionUri(result.getNextPage(), pageSize, patientId, specialty, licenseNumber), "next");
        }

        appendLink(linkHeader, buildCollectionUri(result.getTotalPages(), pageSize, patientId, specialty, licenseNumber), "last");
        return linkHeader.toString();
    }

    private URI buildCollectionUri(final int page,
                                   final int pageSize,
                                   final String patientId,
                                   final String specialty,
                                   final String licenseNumber) {
        final UriBuilder builder = uriInfo.getBaseUriBuilder()
                .path("medics")
                .queryParam("page", page)
                .queryParam("pageSize", pageSize);

        if (patientId != null && !patientId.trim().isEmpty()) {
            builder.queryParam("patientId", patientId);
        }
        if (specialty != null && !specialty.trim().isEmpty()) {
            builder.queryParam("specialty", specialty);
        }
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            builder.queryParam("licenseNumber", licenseNumber);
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
