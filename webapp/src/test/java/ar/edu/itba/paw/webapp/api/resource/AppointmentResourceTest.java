package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CancelAppointmentCommand;
import ar.edu.itba.paw.interfaces.CreateAppointmentCommand;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.AppointmentAvailabilityDay;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateAppointmentDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateAppointmentDto;
import ar.edu.itba.paw.webapp.api.provider.ApiThrowableMapper;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.lang.reflect.Field;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.actorIs;
import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.json;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AppointmentResourceTest {

    private static final UUID MEDIC_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID PATIENT_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");

    @Mock private AppointmentService appointmentService;
    @Mock private UriInfo uriInfo;
    private AppointmentResource resource;

    @Before
    public void setUp() throws Exception {
        resource = new AppointmentResource(appointmentService);
        final Field uriInfoField = AppointmentResource.class.getDeclaredField("uriInfo");
        uriInfoField.setAccessible(true);
        uriInfoField.set(resource, uriInfo);
        when(uriInfo.getBaseUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri("http://localhost/api/"));
        lenient().when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/appointments"));
        authenticate(PATIENT_ID, "ROLE_PATIENT");
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void createReturnsLocationAndAppointmentForMappedRequest() {
        final UUID appointmentId = UUID.randomUUID();
        final LocalDateTime appointmentAt = LocalDateTime.now().plusDays(2).withNano(0);
        final CreateAppointmentDto dto = new CreateAppointmentDto();
        dto.setMedicId(MEDIC_ID.toString());
        dto.setPatientId(PATIENT_ID.toString());
        dto.setAppointmentAt(appointmentAt.toString());
        dto.setReason("Checkup");
        final Appointment created = new Appointment();
        created.setId(appointmentId);
        created.setAppointmentAt(appointmentAt);
        created.setReason("Checkup");
        when(appointmentService.create(argThat((CreateAppointmentCommand command) -> command != null
                        && MEDIC_ID.equals(command.getMedicId()) && PATIENT_ID.equals(command.getPatientId())
                        && appointmentAt.equals(command.getAppointmentAt()) && "Checkup".equals(command.getReason())),
                actorIs(PATIENT_ID, AuthenticatedActor.Role.PATIENT))).thenReturn(created);

        final Response response = resource.createAppointment(dto);

        assertEquals(201, response.getStatus());
        assertEquals("http://localhost/api/appointments/" + appointmentId, response.getLocation().toString());
        final String body = json(response.getEntity());
        assertTrue(body.contains("\"id\":\"" + appointmentId + "\""));
        assertTrue(body.contains("\"reason\":\"Checkup\""));
    }

    @Test
    public void cancelRemovesAppointmentAndReturnsNoContent() {
        authenticate(MEDIC_ID, "ROLE_MEDIC");
        final UUID appointmentId = UUID.randomUUID();
        final UpdateAppointmentDto dto = new UpdateAppointmentDto();
        dto.setStatus("cancelled");
        final Set<UUID> appointments = new HashSet<>(Set.of(appointmentId));
        doAnswer(invocation -> {
            CancelAppointmentCommand command = invocation.getArgument(0);
            appointments.remove(command.getAppointmentId());
            return null;
        }).when(appointmentService).cancel(argThat(command -> command != null
                        && command.getRequestedTransition() == CancelAppointmentCommand.Transition.CANCELLED),
                actorIs(MEDIC_ID, AuthenticatedActor.Role.MEDIC), org.mockito.ArgumentMatchers.any());

        final Response response = resource.updateAppointment(appointmentId.toString(), dto, "\"old\"");

        assertEquals(204, response.getStatus());
        assertFalse(response.hasEntity());
        assertTrue(appointments.isEmpty());
    }

    @Test
    public void cancelRejectsMalformedId() {
        final UpdateAppointmentDto dto = new UpdateAppointmentDto();
        dto.setStatus("CANCELLED");

        assertThrows(InvalidParameterException.class, () -> resource.updateAppointment("invalid", dto, "\"old\""));

    }

    @Test
    public void cancelExplainsConflictWithLinkedRecords() {
        final UpdateAppointmentDto dto = new UpdateAppointmentDto();
        dto.setStatus("CANCELLED");
        doThrow(new DataIntegrityViolationException("Delete failed", new SQLException("Foreign key violation", "23503")))
                .when(appointmentService).cancel(any(), any(), any());

        final ConflictException conflict = assertThrows(ConflictException.class,
                () -> resource.updateAppointment(UUID.randomUUID().toString(), dto, "\"old\""));
        final Response response = new ApiThrowableMapper().toResponse(conflict);

        assertEquals(409, response.getStatus());
        assertTrue(json(response.getEntity()).contains("appointmentHasLinkedRecords"));
    }

    @Test
    public void availabilityReturnsDatesAndCollectionHeaders() {
        final LocalDate from = LocalDate.now().plusDays(1);
        when(appointmentService.getAvailability(
                org.mockito.ArgumentMatchers.eq(MEDIC_ID),
                org.mockito.ArgumentMatchers.eq(PATIENT_ID),
                org.mockito.ArgumentMatchers.eq(from),
                org.mockito.ArgumentMatchers.eq(2),
                actorIs(PATIENT_ID, AuthenticatedActor.Role.PATIENT)))
                .thenReturn(List.of(new AppointmentAvailabilityDay(from, List.of())));

        final Response response = resource.getAvailability(
                MEDIC_ID.toString(), PATIENT_ID.toString(), from.toString(), 2);

        assertEquals(200, response.getStatus());
        assertEquals("1", response.getHeaderString("X-Total-Count"));
        final List<?> days = (List<?>) response.getEntity();
        assertEquals(1, days.size());
        assertTrue(json(days.get(0)).contains("\"date\":\"" + from + "\""));
    }

    private void authenticate(final UUID roleId, final String authority) {
        final PawUserDetails principal = new PawUserDetails(
                roleId, "actor@example.com", "", List.of(new SimpleGrantedAuthority(authority)));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }
}
