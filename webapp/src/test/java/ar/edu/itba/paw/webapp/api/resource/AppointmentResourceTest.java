package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CancelAppointmentCommand;
import ar.edu.itba.paw.interfaces.CreateAppointmentCommand;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.AppointmentAvailabilityDay;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateAppointmentDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateAppointmentDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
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
        when(uriInfo.getBaseUriBuilder()).thenReturn(UriBuilder.fromUri("http://localhost/api/"));
        lenient().when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/appointments"));
        authenticate(PATIENT_ID, "ROLE_PATIENT");
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void createMapsRequestAndActorToOneUseCase() {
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
        when(appointmentService.create(any(CreateAppointmentCommand.class), any(AuthenticatedActor.class)))
                .thenReturn(created);

        final Response response = resource.createAppointment(dto);

        assertEquals(201, response.getStatus());
        assertEquals("http://localhost/api/appointments/" + appointmentId, response.getLocation().toString());
        final ArgumentCaptor<CreateAppointmentCommand> command = ArgumentCaptor.forClass(CreateAppointmentCommand.class);
        final ArgumentCaptor<AuthenticatedActor> actor = ArgumentCaptor.forClass(AuthenticatedActor.class);
        verify(appointmentService).create(command.capture(), actor.capture());
        assertEquals(MEDIC_ID, command.getValue().getMedicId());
        assertEquals(PATIENT_ID, command.getValue().getPatientId());
        assertEquals(appointmentAt, command.getValue().getAppointmentAt());
        assertEquals("Checkup", command.getValue().getReason());
        assertEquals(PATIENT_ID, actor.getValue().getRoleId());
        assertEquals(AuthenticatedActor.Role.PATIENT, actor.getValue().getRole());
    }

    @Test
    public void cancelDelegatesOneTransitionAndReturnsNoContent() {
        authenticate(MEDIC_ID, "ROLE_MEDIC");
        final UUID appointmentId = UUID.randomUUID();
        final UpdateAppointmentDto dto = new UpdateAppointmentDto();
        dto.setStatus("cancelled");

        final Response response = resource.updateAppointment(appointmentId.toString(), dto);

        assertEquals(204, response.getStatus());
        final ArgumentCaptor<CancelAppointmentCommand> command = ArgumentCaptor.forClass(CancelAppointmentCommand.class);
        final ArgumentCaptor<AuthenticatedActor> actor = ArgumentCaptor.forClass(AuthenticatedActor.class);
        verify(appointmentService).cancel(command.capture(), actor.capture());
        assertEquals(appointmentId, command.getValue().getAppointmentId());
        assertEquals(CancelAppointmentCommand.Transition.CANCELLED, command.getValue().getRequestedTransition());
        assertEquals(MEDIC_ID, actor.getValue().getRoleId());
        assertEquals(AuthenticatedActor.Role.MEDIC, actor.getValue().getRole());
    }

    @Test
    public void cancelRejectsMalformedIdBeforeCallingService() {
        final UpdateAppointmentDto dto = new UpdateAppointmentDto();
        dto.setStatus("CANCELLED");

        assertThrows(InvalidParameterException.class, () -> resource.updateAppointment("invalid", dto));

        verify(appointmentService, never()).cancel(any(), any());
    }

    @Test
    public void availabilityDelegatesRangeAndMapsCollectionHeaders() {
        final LocalDate from = LocalDate.now().plusDays(1);
        when(appointmentService.getAvailability(
                org.mockito.ArgumentMatchers.eq(MEDIC_ID),
                org.mockito.ArgumentMatchers.eq(PATIENT_ID),
                org.mockito.ArgumentMatchers.eq(from),
                org.mockito.ArgumentMatchers.eq(2),
                any(AuthenticatedActor.class)))
                .thenReturn(List.of(new AppointmentAvailabilityDay(from, List.of())));

        final Response response = resource.getAvailability(
                MEDIC_ID.toString(), PATIENT_ID.toString(), from.toString(), 2);

        assertEquals(200, response.getStatus());
        assertEquals("1", response.getHeaderString("X-Total-Count"));
        final ArgumentCaptor<AuthenticatedActor> actor = ArgumentCaptor.forClass(AuthenticatedActor.class);
        verify(appointmentService).getAvailability(
                org.mockito.ArgumentMatchers.eq(MEDIC_ID),
                org.mockito.ArgumentMatchers.eq(PATIENT_ID),
                org.mockito.ArgumentMatchers.eq(from),
                org.mockito.ArgumentMatchers.eq(2),
                actor.capture());
        assertEquals(PATIENT_ID, actor.getValue().getRoleId());
        assertTrue(response.hasEntity());
    }

    private void authenticate(final UUID roleId, final String authority) {
        final PawUserDetails principal = new PawUserDetails(
                roleId, "actor@example.com", "", List.of(new SimpleGrantedAuthority(authority)));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }
}
