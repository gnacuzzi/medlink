package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.CreateSchedulesCommand;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.webapp.api.dto.CreateScheduleDto;
import ar.edu.itba.paw.webapp.api.dto.CreateSchedulesDto;
import ar.edu.itba.paw.webapp.api.dto.ScheduleDto;
import ar.edu.itba.paw.webapp.api.dto.ScheduleRequestData;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiCollectionResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiParameters;
import ar.edu.itba.paw.webapp.auth.ApiSecurityContext;
import org.springframework.stereotype.Controller;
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
        final UUID medicUuid = ApiParameters.optionalUuid(medicId);
        if (medicUuid == null) {
            return ApiProblemResponses.response(400, "A valid medicId is required.", uriInfo);
        }

        final List<ScheduleDto> body = scheduleService.getMedicSchedules(medicUuid).stream()
                .map(schedule -> ScheduleDto.fromSchedule(schedule, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<ScheduleDto>> entity = new GenericEntity<List<ScheduleDto>>(body) { };

        return ApiCollectionResponses.collection(entity, body.size());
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
        final PawUserDetails principal = ApiSecurityContext.principal();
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
        final PawUserDetails principal = ApiSecurityContext.principal();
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
                ApiParameters.requiredUuid(requestDto.scheduleMedicId(), "Invalid medic id"),
                requestDto.scheduleWeekdays().stream()
                        .map(value -> ApiParameters.requiredEnum(value, DayOfWeek.class, "Invalid weekday"))
                        .collect(Collectors.toList()),
                ApiParameters.requiredTime(requestDto.scheduleStartTime(), "Invalid start time"),
                ApiParameters.requiredTime(requestDto.scheduleEndTime(), "Invalid end time")
        );
    }

    @DELETE
    @Path("{id}")
    public Response deleteSchedule(@PathParam("id") final String id,
                                   @QueryParam("slotStartTime") final String slotStartTime) {
        final UUID scheduleId = ApiParameters.optionalUuid(id);
        if (scheduleId == null) {
            return ApiProblemResponses.response(400, "Invalid schedule id.", uriInfo);
        }
        final PawUserDetails principal = ApiSecurityContext.principal();
        if (isBlank(slotStartTime)) {
            scheduleService.deleteSchedule(scheduleId, principal.getUsername());
            return Response.noContent().build();
        }

        final LocalTime parsedSlotStartTime = ApiParameters.requiredTime(slotStartTime, "Invalid slot start time");
        scheduleService.deleteScheduleSlot(scheduleId, parsedSlotStartTime, principal.getUsername());
        return Response.noContent().build();
    }

    private boolean isBlank(final String value) {
        return value == null || value.trim().isEmpty();
    }

    private Optional<Schedule> findSchedule(final String id) {
        final UUID scheduleId = ApiParameters.optionalUuid(id);
        return scheduleId == null ? Optional.empty() : scheduleService.findById(scheduleId);
    }

}
