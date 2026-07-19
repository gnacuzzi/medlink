package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.AppointmentFilter;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.dto.AppointmentAvailabilityDayDto;
import ar.edu.itba.paw.webapp.api.dto.AppointmentDto;
import ar.edu.itba.paw.webapp.api.dto.CreateAppointmentDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateAppointmentDto;
import ar.edu.itba.paw.webapp.api.handler.CancelAppointmentHandler;
import ar.edu.itba.paw.webapp.api.handler.CreateAppointmentHandler;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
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
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("appointments")
@Controller
@Produces({VndMediaType.APPOINTMENT_V1, MediaType.APPLICATION_JSON})
public class AppointmentResource {

    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final MedicService medicService;
    private final CreateAppointmentHandler createAppointmentHandler;
    private final CancelAppointmentHandler cancelAppointmentHandler;

    @Context
    private UriInfo uriInfo;

    public AppointmentResource(final AppointmentService appointmentService,
                               final PatientService patientService,
                               final MedicService medicService,
                               final CreateAppointmentHandler createAppointmentHandler,
                               final CancelAppointmentHandler cancelAppointmentHandler) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.medicService = medicService;
        this.createAppointmentHandler = createAppointmentHandler;
        this.cancelAppointmentHandler = cancelAppointmentHandler;
    }

    @GET
    public Response getAppointments(@QueryParam("medicId") final String medicId,
                                    @QueryParam("patientId") final String patientId,
                                    @QueryParam("from") final String from,
                                    @QueryParam("to") final String to,
                                    @QueryParam("status") final String status,
                                    @QueryParam("descending") @DefaultValue("false") final boolean descending,
                                    @QueryParam("page") @DefaultValue("1") final int page,
                                    @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        final AppointmentFilter filter = buildFilter(medicId, patientId, from, to, status, descending, page, pageSize);
        if (filter == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final PaginatedResult<Appointment> result = appointmentService.findAll(filter);

        final List<AppointmentDto> body = result.getItems().stream()
                .map(appointment -> AppointmentDto.fromAppointment(appointment, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<AppointmentDto>> entity = new GenericEntity<List<AppointmentDto>>(body) { };

        final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                .header("X-Total-Count", result.getTotalItems());

        final String linkHeader = buildLinkHeader(result, medicId, patientId, from, to, status, descending, filter.getPageSize());
        if (!linkHeader.isBlank()) {
            responseBuilder.header("Link", linkHeader);
        }

        return responseBuilder.build();
    }

    @GET
    @Path("{id}")
    public Response getAppointment(@PathParam("id") final String id,
                    @Context final Request request) {
        final Optional<Appointment> appointmentOpt = findAppointment(id);
        if (!appointmentOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        final EntityTag eTag = ApiCacheSupport.eTagOf(appointmentOpt.get().getId(), appointmentOpt.get().getUpdatedAt());
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }

        return Response.ok(AppointmentDto.fromAppointment(appointmentOpt.get(), uriInfo))
                .tag(eTag)
                .cacheControl(ApiCacheSupport.revalidate())
                .build();
    }

    @GET
    @Path("availability")
    public Response getAvailability(@QueryParam("medicId") final String medicId,
                                    @QueryParam("patientId") final String patientId,
                                    @QueryParam("from") final String from,
                                    @QueryParam("days") @DefaultValue("15") final int days) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);

        final UUID medicUuid = parseUuidOrNull(medicId);
        final UUID patientUuid = parseUuidOrNull(patientId);
        final LocalDate startDate = parseDateOrNull(from);

        if (medicUuid == null || patientUuid == null || startDate == null || days < 1 || days > 30) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        if (!canAccessAvailability(principal, medicUuid, patientUuid)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final List<AppointmentAvailabilityDayDto> body = new ArrayList<>();
        for (int offset = 0; offset < days; offset++) {
            final LocalDate currentDate = startDate.plusDays(offset);
            body.add(AppointmentAvailabilityDayDto.of(
                    currentDate,
                    appointmentService.getTimeSlotsAvailableByDate(medicUuid, patientUuid, currentDate)
            ));
        }

        final GenericEntity<List<AppointmentAvailabilityDayDto>> entity =
                new GenericEntity<List<AppointmentAvailabilityDayDto>>(body) { };

        return Response.ok(entity)
                .header("X-Total-Count", body.size())
                .build();
    }

    @PATCH
    @Path("{id}")
    @Consumes({VndMediaType.APPOINTMENT_V1, MediaType.APPLICATION_JSON})
    public Response updateAppointment(@PathParam("id") final String id,
                                      final UpdateAppointmentDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);

        final String status = requestDto == null || requestDto.getStatus() == null
                ? null
                : requestDto.getStatus().trim().toUpperCase();
        if (!"CANCELLED".equals(status)) {
            final Map<String, String> fieldErrors = new LinkedHashMap<>();
            fieldErrors.put("status", "Only the CANCELLED status transition is supported");
            throw new ApiValidationException("Validation failed.", fieldErrors);
        }

        final Optional<Appointment> appointmentOpt = findAppointment(id);
        if (!appointmentOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        try {
            cancelAppointmentHandler.handle(id, principal);
        } catch (CancelAppointmentHandler.AppointmentNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        } catch (CancelAppointmentHandler.ForbiddenOperationException e) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final AppointmentDto body = AppointmentDto.fromAppointment(appointmentOpt.get(), uriInfo);
        body.setStatus("CANCELLED");
        return Response.ok(body).build();
    }

    @POST
    @Consumes({VndMediaType.APPOINTMENT_V1, MediaType.APPLICATION_JSON})
    public Response createAppointment(final CreateAppointmentDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        final Appointment created;
        try {
            created = createAppointmentHandler.handle(requestDto, principal);
        } catch (CreateAppointmentHandler.ForbiddenOperationException e) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("appointments")
                        .path(created.getId().toString())
                        .build())
                .entity(AppointmentDto.fromAppointment(created, uriInfo))
                .build();
    }

    private Optional<Appointment> findAppointment(final String id) {
        final UUID appointmentId = parseUuidOrNull(id);
        return appointmentId == null ? Optional.empty() : appointmentService.findById(appointmentId);
    }

    private PawUserDetails requirePrincipal(final Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        return (PawUserDetails) authentication.getPrincipal();
    }

    private boolean canAccessAvailability(final PawUserDetails principal,
                                          final UUID medicId,
                                          final UUID patientId) {
        if (principal.isPatient()) {
            final Patient patient = patientService.findByEmail(principal.getUsername())
                    .orElseThrow(() -> new InvalidParameterException("Patient not found"));
            return patient.getId().equals(patientId);
        }

        if (principal.isMedic()) {
            final Medic medic = medicService.findByEmail(principal.getUsername())
                    .orElseThrow(() -> new InvalidParameterException("Medic not found"));
            return medic.getId().equals(medicId);
        }

        return false;
    }

    private AppointmentFilter buildFilter(final String medicId,
                                          final String patientId,
                                          final String from,
                                          final String to,
                                          final String status,
                                          final boolean descending,
                                          final int page,
                                          final int pageSize) {
        final UUID medicUuid = parseUuidOrNull(medicId);
        final UUID patientUuid = parseUuidOrNull(patientId);
        final LocalDateTime startDateTime = parseDateTimeFilterOrNull(from);
        final LocalDateTime endDateTime = parseDateTimeFilterOrNull(to);
        final AppointmentFilter.Status parsedStatus = parseStatusOrNull(status);

        if ((medicId != null && medicUuid == null)
                || (patientId != null && patientUuid == null)
                || (from != null && startDateTime == null)
                || (to != null && endDateTime == null)
                || (status != null && parsedStatus == null)) {
            return null;
        }

        return new AppointmentFilter(
                medicUuid,
                patientUuid,
                startDateTime,
                endDateTime,
                parsedStatus,
                descending,
                page,
                pageSize
        );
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

    private LocalDateTime parseDateTimeFilterOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value);
        } catch (Exception e) {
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

    private AppointmentFilter.Status parseStatusOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return AppointmentFilter.Status.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String buildLinkHeader(final PaginatedResult<Appointment> result,
                                   final String medicId,
                                   final String patientId,
                                   final String from,
                                   final String to,
                                   final String status,
                                   final boolean descending,
                                   final int pageSize) {
        if (result.getTotalPages() == 0) {
            return formatLink(buildCollectionUri(1, pageSize, medicId, patientId, from, to, status, descending), "self");
        }

        final StringBuilder linkHeader = new StringBuilder();
        appendLink(linkHeader, buildCollectionUri(result.getCurrentPage(), pageSize, medicId, patientId, from, to, status, descending), "self");
        appendLink(linkHeader, buildCollectionUri(1, pageSize, medicId, patientId, from, to, status, descending), "first");
        if (result.hasPrevious()) {
            appendLink(linkHeader, buildCollectionUri(result.getPreviousPage(), pageSize, medicId, patientId, from, to, status, descending), "prev");
        }
        if (result.hasNext()) {
            appendLink(linkHeader, buildCollectionUri(result.getNextPage(), pageSize, medicId, patientId, from, to, status, descending), "next");
        }
        appendLink(linkHeader, buildCollectionUri(result.getTotalPages(), pageSize, medicId, patientId, from, to, status, descending), "last");
        return linkHeader.toString();
    }

    private URI buildCollectionUri(final int page,
                                   final int pageSize,
                                   final String medicId,
                                   final String patientId,
                                   final String from,
                                   final String to,
                                   final String status,
                                   final boolean descending) {
        final UriBuilder builder = uriInfo.getBaseUriBuilder()
                .path("appointments")
                .queryParam("page", page)
                .queryParam("pageSize", pageSize)
                .queryParam("descending", descending);
        if (medicId != null && !medicId.trim().isEmpty()) {
            builder.queryParam("medicId", medicId);
        }
        if (patientId != null && !patientId.trim().isEmpty()) {
            builder.queryParam("patientId", patientId);
        }
        if (from != null && !from.trim().isEmpty()) {
            builder.queryParam("from", from);
        }
        if (to != null && !to.trim().isEmpty()) {
            builder.queryParam("to", to);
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
