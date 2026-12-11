package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.CreateSchedulesCommand;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.webapp.api.dto.CreateSchedulesDto;
import ar.edu.itba.paw.webapp.api.dto.CreateScheduleDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.lang.reflect.Field;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.json;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ScheduleResourceTest {

    private static final UUID MEDIC_ID = UUID.fromString("2c71bb6e-e700-4d51-8c5d-66641341744c");
    private static final String MEDIC_EMAIL = "medic@example.com";

    @Mock
    private ScheduleService scheduleService;
    @Mock
    private UriInfo uriInfo;

    private ScheduleResource resource;

    @Before
    public void setUp() throws Exception {
        resource = new ScheduleResource(scheduleService);
        final Field uriInfoField = ScheduleResource.class.getDeclaredField("uriInfo");
        uriInfoField.setAccessible(true);
        uriInfoField.set(resource, uriInfo);
        when(uriInfo.getBaseUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri("http://localhost/api/"));

        final PawUserDetails principal = new PawUserDetails(
                MEDIC_ID, MEDIC_EMAIL, "password", List.of(new SimpleGrantedAuthority("ROLE_MEDIC")));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @After
    public void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void createSchedulesReturnsBothRequestedWeekdays() {
        // 1. Precondiciones
        final CreateSchedulesDto dto = new CreateSchedulesDto();
        dto.setMedicId(MEDIC_ID.toString());
        dto.setWeekdays(List.of("MONDAY", "WEDNESDAY"));
        dto.setStartTime("09:00");
        dto.setEndTime("10:00");
        when(scheduleService.createSchedules(
                argThat((CreateSchedulesCommand command) -> command != null
                        && MEDIC_ID.equals(command.getMedicId())
                        && List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY).equals(command.getWeekdays())
                        && LocalTime.of(9, 0).equals(command.getStartTime())
                        && LocalTime.of(10, 0).equals(command.getEndTime())), eq(MEDIC_EMAIL)))
                .thenReturn(List.of(schedule(DayOfWeek.MONDAY), schedule(DayOfWeek.WEDNESDAY)));

        // 2. Una única invocación al resource bajo prueba
        final Response response = resource.createSchedules(dto);

        // 3. Postcondiciones
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        assertEquals("http://localhost/api/schedules", response.getLocation().toString());
        final List<?> body = (List<?>) response.getEntity();
        assertEquals(2, body.size());
        assertTrue(json(body.get(0)).contains("\"weekday\":\"MONDAY\""));
        assertTrue(json(body.get(1)).contains("\"weekday\":\"WEDNESDAY\""));
    }

    @Test
    public void createScheduleKeepsSingleResourceContract() {
        // 1. Precondiciones
        final CreateScheduleDto dto = new CreateScheduleDto();
        dto.setMedicId(MEDIC_ID.toString());
        dto.setWeekday("MONDAY");
        dto.setStartTime("09:00");
        dto.setEndTime("10:00");
        final Schedule created = schedule(DayOfWeek.MONDAY);
        when(scheduleService.createSchedules(
                org.mockito.ArgumentMatchers.any(CreateSchedulesCommand.class),
                org.mockito.ArgumentMatchers.eq(MEDIC_EMAIL)))
                .thenReturn(List.of(created));

        // 2. Una única invocación al resource bajo prueba
        final Response response = resource.createSchedule(dto);

        // 3. Postcondiciones
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        assertEquals("http://localhost/api/schedules/" + created.getId(), response.getLocation().toString());
    }

    @Test
    public void deleteScheduleRejectsMalformedId() {
        // 1. Precondiciones: id inválido

        // 2. Una única invocación al resource bajo prueba
        final Response response = resource.deleteSchedule("not-a-uuid", null);

        // 3. Postcondiciones
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());

    }

    @Test
    public void deleteScheduleWithoutIntervalKeepsWholeDeleteContract() {
        final UUID scheduleId = UUID.randomUUID();

        final List<LocalTime> slots = new ArrayList<>(List.of(LocalTime.NOON, LocalTime.of(12, 30)));
        doAnswer(invocation -> {
            slots.clear();
            return null;
        }).when(scheduleService).deleteSchedule(scheduleId, MEDIC_EMAIL);

        final Response response = resource.deleteSchedule(scheduleId.toString(), null);

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        assertFalse(response.hasEntity());
        assertTrue(slots.isEmpty());
    }

    @Test
    public void deleteScheduleWithSlotStartKeepsOtherSlots() {
        final UUID scheduleId = UUID.randomUUID();

        final List<LocalTime> slots = new ArrayList<>(List.of(LocalTime.NOON, LocalTime.of(12, 30)));
        doAnswer(invocation -> {
            slots.remove(invocation.<LocalTime>getArgument(1));
            return null;
        }).when(scheduleService).deleteScheduleSlot(eq(scheduleId),
                org.mockito.ArgumentMatchers.any(LocalTime.class), eq(MEDIC_EMAIL));

        final Response response = resource.deleteSchedule(scheduleId.toString(), "12:00");

        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        assertFalse(response.hasEntity());
        assertEquals(List.of(LocalTime.of(12, 30)), slots);
    }

    private Schedule schedule(final DayOfWeek weekday) {
        final Schedule schedule = new Schedule();
        schedule.setId(UUID.randomUUID());
        schedule.setMedicId(MEDIC_ID);
        schedule.setWeekday(weekday);
        schedule.setStartTime(LocalTime.of(9, 0));
        schedule.setEndTime(LocalTime.of(10, 0));
        return schedule;
    }
}
