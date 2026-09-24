package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.CreateSchedulesCommand;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateScheduleDto;
import ar.edu.itba.paw.webapp.api.dto.CreateSchedulesDto;
import ar.edu.itba.paw.webapp.api.dto.ScheduleDto;
import ar.edu.itba.paw.webapp.api.dto.ScheduleRequestData;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("schedules")
@Controller
@Produces({VndMediaType.SCHEDULE_V1, MediaType.APPLICATION_JSON})
public class ScheduleResource {

    private final ScheduleService scheduleService;

    @Context
    private UriInfo uriInfo;

    public ScheduleResource(final ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GET
    public Response getSchedules(@QueryParam("medicId") final String medicId) {
        final UUID medicUuid = parseUuidOrNull(medicId);
        if (medicUuid == null) {
            return ApiProblemResponses.response(400, "A valid medicId is required.", uriInfo);
        }

        final List<ScheduleDto> body = scheduleService.getMedicSchedules(medicUuid).stream()
                .map(schedule -> ScheduleDto.fromSchedule(schedule, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<ScheduleDto>> entity = new GenericEntity<List<ScheduleDto>>(body) { };

        return Response.ok(entity)
                .header("X-Total-Count", body.size())
                .build();
    }

    @GET
    @Path("{id}")
    public Response getSchedule(@PathParam("id") final String id) {
        final Optional<Schedule> scheduleOpt = findSchedule(id);
        if (!scheduleOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Schedule not found.", uriInfo);
        }
        return Response.ok(ScheduleDto.fromSchedule(scheduleOpt.get(), uriInfo)).build();
    }

    @POST
    @Consumes({VndMediaType.SCHEDULE_V1, MediaType.APPLICATION_JSON})
    public Response createSchedule(@NotNull @Valid final CreateScheduleDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        final Schedule created = scheduleService.createSchedules(toCommand(requestDto), principal.getUsername()).get(0);

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("schedules")
                        .path(created.getId().toString())
                        .build())
                .entity(ScheduleDto.fromSchedule(created, uriInfo))
                .build();
    }

    @POST
    @Path("batch")
    @Consumes({VndMediaType.SCHEDULE_V1, MediaType.APPLICATION_JSON})
    public Response createSchedules(@NotNull @Valid final CreateSchedulesDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        final List<ScheduleDto> body = scheduleService.createSchedules(toCommand(requestDto), principal.getUsername()).stream()
                .map(schedule -> ScheduleDto.fromSchedule(schedule, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<ScheduleDto>> entity = new GenericEntity<List<ScheduleDto>>(body) { };

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("schedules")
                        .build())
                .entity(entity)
                .build();
    }

    private CreateSchedulesCommand toCommand(final ScheduleRequestData requestDto) {
        return new CreateSchedulesCommand(
                UUID.fromString(requestDto.scheduleMedicId().trim()),
                requestDto.scheduleWeekdays().stream()
                        .map(value -> DayOfWeek.valueOf(value.trim().toUpperCase()))
                        .collect(Collectors.toList()),
                LocalTime.parse(requestDto.scheduleStartTime().trim()),
                LocalTime.parse(requestDto.scheduleEndTime().trim())
        );
    }

    @DELETE
    @Path("{id}")
    public Response deleteSchedule(@PathParam("id") final String id) {
        final UUID scheduleId = parseUuidOrNull(id);
        if (scheduleId == null) {
            return ApiProblemResponses.response(400, "Invalid schedule id.", uriInfo);
        }
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        scheduleService.deleteSchedule(scheduleId, principal.getUsername());
        return Response.noContent().build();
    }

    private Optional<Schedule> findSchedule(final String id) {
        final UUID scheduleId = parseUuidOrNull(id);
        return scheduleId == null ? Optional.empty() : scheduleService.findById(scheduleId);
    }

    private PawUserDetails requirePrincipal(final Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        return (PawUserDetails) authentication.getPrincipal();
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

}
