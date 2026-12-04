package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CancelAppointmentCommand;
import ar.edu.itba.paw.interfaces.CreateAppointmentCommand;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.AppointmentFilter;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiCollectionResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiParameters;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.dto.AppointmentAvailabilityDayDto;
import ar.edu.itba.paw.webapp.api.dto.AppointmentDto;
import ar.edu.itba.paw.webapp.api.dto.CreateAppointmentDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateAppointmentDto;
import ar.edu.itba.paw.webapp.auth.ApiSecurityContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;

import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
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
import javax.ws.rs.core.UriInfo;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("appointments")
@Controller
@Produces({VndMediaType.APPOINTMENT_V1, MediaType.APPLICATION_JSON})
public class AppointmentResource {

    private static final String FOREIGN_KEY_VIOLATION = "23503";

    private final AppointmentService appointmentService;

    @Context
    private UriInfo uriInfo;

    public AppointmentResource(final AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GET
    public Response getAppointments(@QueryParam("medicId") final String medicId,
                                    @QueryParam("patientId") final String patientId,
                                    @QueryParam("from") final String from,
                                    @QueryParam("to") final String to,
                                    @QueryParam("status") final String status,
                                    @QueryParam("descending") @DefaultValue("false") final boolean descending,
                                    @QueryParam("page") @DefaultValue(PaginationConstants.DEFAULT_PAGE_PARAM) final int page,
                                    @QueryParam("pageSize") @DefaultValue(PaginationConstants.DEFAULT_PAGE_SIZE_PARAM) final int pageSize) {
        final AppointmentFilter filter = buildFilter(medicId, patientId, from, to, status, descending, page, pageSize);
        if (filter == null) {
            return ApiProblemResponses.response(400, "Invalid appointment filters.", uriInfo);
        }

        final PaginatedResult<Appointment> result = appointmentService.findAll(filter, ApiSecurityContext.actor());

        final List<AppointmentDto> body = result.getItems().stream()
                .map(appointment -> AppointmentDto.fromAppointment(appointment, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<AppointmentDto>> entity = new GenericEntity<List<AppointmentDto>>(body) { };

        return ApiCollectionResponses.paginated(entity, result, uriInfo);
    }

    @GET
    @Path("{id}")
    public Response getAppointment(@PathParam("id") final String id,
                    @Context final Request request) {
        final Optional<Appointment> appointmentOpt = findAppointment(id, ApiSecurityContext.actor());
        if (!appointmentOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Appointment not found.", uriInfo);
        }
        final AppointmentDto detail = AppointmentDto.fromAppointment(appointmentOpt.get(), uriInfo);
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

    @GET
    @Path("availability")
    public Response getAvailability(@QueryParam("medicId") final String medicId,
                                    @QueryParam("patientId") final String patientId,
                                    @QueryParam("from") final String from,
                                    @QueryParam("days") @DefaultValue("15") final int days) {
        final UUID medicUuid = ApiParameters.optionalUuid(medicId);
        final UUID patientUuid = ApiParameters.optionalUuid(patientId);
        final LocalDate startDate = ApiParameters.optionalDate(from);

        if (medicUuid == null || patientUuid == null || startDate == null || days < 1 || days > 30) {
            return ApiProblemResponses.response(400, "Invalid availability parameters.", uriInfo);
        }

        final List<AppointmentAvailabilityDayDto> body = appointmentService
                .getAvailability(medicUuid, patientUuid, startDate, days, ApiSecurityContext.actor())
                .stream()
                .map(AppointmentAvailabilityDayDto::fromAvailability)
                .collect(Collectors.toList());

        final GenericEntity<List<AppointmentAvailabilityDayDto>> entity =
                new GenericEntity<List<AppointmentAvailabilityDayDto>>(body) { };

        return ApiCollectionResponses.collection(entity, body.size());
    }

    @PATCH
    @Path("{id}")
    @Consumes({VndMediaType.APPOINTMENT_V1, MediaType.APPLICATION_JSON})
    public Response updateAppointment(@PathParam("id") final String id,
                                      @NotNull @Valid final UpdateAppointmentDto requestDto,
                                      @HeaderParam("If-Match") final String ifMatch) {
        final UUID appointmentId = ApiParameters.requiredUuid(id, "Invalid appointment id");
        try {
            appointmentService.cancel(
                    new CancelAppointmentCommand(appointmentId, ApiParameters.requiredEnum(requestDto.getStatus(),
                            CancelAppointmentCommand.Transition.class,
                            "Only the CANCELLED status transition is supported")),
                    ApiSecurityContext.actor(),
                    ApiCacheSupport.requireIfMatch(ifMatch, appointment -> AppointmentDto.fromAppointment(appointment, uriInfo).entityTag())
            );
        } catch (DataIntegrityViolationException exception) {
            if (exception.getMostSpecificCause() instanceof SQLException sqlException
                    && FOREIGN_KEY_VIOLATION.equals(sqlException.getSQLState())) {
                throw new ConflictException(Map.of("form", "appointmentHasLinkedRecords"),
                        "This appointment cannot be canceled because it has linked records.");
            }
            throw exception;
        }
        return Response.noContent().build();
    }

    @POST
    @Consumes({VndMediaType.APPOINTMENT_V1, MediaType.APPLICATION_JSON})
    public Response createAppointment(@NotNull @Valid final CreateAppointmentDto requestDto) {
        final Appointment created = appointmentService.create(
                new CreateAppointmentCommand(
                        ApiParameters.optionalUuid(requestDto.getMedicId()),
                        ApiParameters.optionalUuid(requestDto.getPatientId()),
                        ApiParameters.optionalDateTime(requestDto.getAppointmentAt()),
                        requestDto.getReason()
                ),
                ApiSecurityContext.actor()
        );

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("appointments")
                        .path(created.getId().toString())
                        .build())
                .entity(AppointmentDto.fromAppointment(created, uriInfo))
                .build();
    }

    private Optional<Appointment> findAppointment(final String id, final AuthenticatedActor actor) {
        final UUID appointmentId = ApiParameters.optionalUuid(id);
        return appointmentId == null ? Optional.empty() : appointmentService.findById(appointmentId, actor);
    }

    private AppointmentFilter buildFilter(final String medicId,
                                          final String patientId,
                                          final String from,
                                          final String to,
                                          final String status,
                                          final boolean descending,
                                          final int page,
                                          final int pageSize) {
        final UUID medicUuid = ApiParameters.optionalUuid(medicId);
        final UUID patientUuid = ApiParameters.optionalUuid(patientId);
        final LocalDateTime startDateTime = ApiParameters.optionalDateTime(from);
        final LocalDateTime endDateTime = ApiParameters.optionalDateTime(to);
        final AppointmentFilter.Status parsedStatus = ApiParameters.optionalEnum(status, AppointmentFilter.Status.class);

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

}
