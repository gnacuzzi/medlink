package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.webapp.api.dto.ScheduleDto;
import org.springframework.stereotype.Controller;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("schedules")
@Controller
@Produces(MediaType.APPLICATION_JSON)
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
            return Response.status(Response.Status.BAD_REQUEST).build();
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
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(ScheduleDto.fromSchedule(scheduleOpt.get(), uriInfo)).build();
    }

    private Optional<Schedule> findSchedule(final String id) {
        final UUID scheduleId = parseUuidOrNull(id);
        return scheduleId == null ? Optional.empty() : scheduleService.findById(scheduleId);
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
