package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateScheduleDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.webapp.api.dto.ScheduleDto;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("schedules")
@Controller
@Produces({VndMediaType.SCHEDULE_V1, MediaType.APPLICATION_JSON})
public class ScheduleResource {

    private final ScheduleService scheduleService;
    private final MedicService medicService;
    private final Validator validator;

    @Context
    private UriInfo uriInfo;

    public ScheduleResource(final ScheduleService scheduleService,
                            final MedicService medicService,
                            final Validator validator) {
        this.scheduleService = scheduleService;
        this.medicService = medicService;
        this.validator = validator;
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

    @POST
    @Consumes({VndMediaType.SCHEDULE_V1, MediaType.APPLICATION_JSON})
    public Response createSchedule(final CreateScheduleDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        if (!principal.isMedic()) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        validate(requestDto);

        final UUID medicId = parseUuidOrNull(requestDto.getMedicId());
        final DayOfWeek weekday = parseWeekdayOrNull(requestDto.getWeekday());
        final LocalTime startTime = parseTimeOrNull(requestDto.getStartTime());
        final LocalTime endTime = parseTimeOrNull(requestDto.getEndTime());

        if (medicId == null || weekday == null || startTime == null || endTime == null) {
            final Map<String, String> fieldErrors = new LinkedHashMap<>();
            if (medicId == null) {
                fieldErrors.put("medicId", "Medic id is invalid");
            }
            if (weekday == null) {
                fieldErrors.put("weekday", "Weekday is invalid");
            }
            if (startTime == null) {
                fieldErrors.put("startTime", "Start time is invalid");
            }
            if (endTime == null) {
                fieldErrors.put("endTime", "End time is invalid");
            }
            throw new ApiValidationException("Validation failed.", fieldErrors);
        }

        final Medic currentMedic = medicService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new InvalidParameterException("Medic not found"));
        if (!currentMedic.getId().equals(medicId)) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        final Schedule created = scheduleService.createSchedule(medicId, weekday, startTime, endTime);
        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("schedules")
                        .path(created.getId().toString())
                        .build())
                .entity(ScheduleDto.fromSchedule(created, uriInfo))
                .build();
    }

    @DELETE
    @Path("{id}")
    public Response deleteSchedule(@PathParam("id") final String id) {
        final UUID scheduleId = parseUuidOrNull(id);
        if (scheduleId == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        if (!scheduleService.findById(scheduleId).isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        scheduleService.deleteSchedule(scheduleId);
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


    private void validate(final CreateScheduleDto requestDto) {
        final Map<String, String> fieldErrors = new LinkedHashMap<>();

        if (requestDto == null) {
            throw new ApiValidationException("Validation failed.", fieldErrors);
        }

        final Set<ConstraintViolation<CreateScheduleDto>> violations = validator.validate(requestDto);
        for (ConstraintViolation<CreateScheduleDto> violation : violations) {
            fieldErrors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }

        if (!fieldErrors.isEmpty()) {
            throw new ApiValidationException("Validation failed.", fieldErrors);
        }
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

    private DayOfWeek parseWeekdayOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return DayOfWeek.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private LocalTime parseTimeOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(value.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
