package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateRequestPrescriptionCommand;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.interfaces.UpdateRequestPrescriptionCommand;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionFilter;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;
import ar.edu.itba.paw.webapp.api.dto.CreateRequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateRequestPrescriptionDto;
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
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class RequestPrescriptionResourceTest {

    private static final UUID PATIENT_ID = UUID.randomUUID();
    private static final UUID MEDIC_ID = UUID.randomUUID();

    @Mock private RequestPrescriptionService requestPrescriptionService;
    @Mock private UriInfo uriInfo;
    private RequestPrescriptionResource resource;

    @Before
    public void setUp() throws Exception {
        resource = new RequestPrescriptionResource(requestPrescriptionService);
        final Field uriInfoField = RequestPrescriptionResource.class.getDeclaredField("uriInfo");
        uriInfoField.setAccessible(true);
        uriInfoField.set(resource, uriInfo);
        when(uriInfo.getBaseUriBuilder()).thenReturn(UriBuilder.fromUri("http://localhost/api/"));
        lenient().when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/prescription-requests"));
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void createOnlyMapsHttpDtoAndDelegatesOneUseCase() {
        // 1. Precondiciones
        authenticate(PATIENT_ID, "ROLE_PATIENT");
        final UUID prescriptionId = UUID.randomUUID();
        final CreateRequestPrescriptionDto dto = new CreateRequestPrescriptionDto();
        dto.setOldPrescriptionId(prescriptionId.toString());
        dto.setPatientReason("Need refill");
        final RequestPrescription created = request(UUID.randomUUID(), RequestPrescriptionStatus.PENDING);
        when(requestPrescriptionService.requestRefill(
                any(CreateRequestPrescriptionCommand.class), any(AuthenticatedActor.class))).thenReturn(created);

        // 2. Ejercitar la class under test
        final Response response = resource.createPrescriptionRequest(dto);

        // 3. Postcondiciones
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        final ArgumentCaptor<CreateRequestPrescriptionCommand> command =
                ArgumentCaptor.forClass(CreateRequestPrescriptionCommand.class);
        final ArgumentCaptor<AuthenticatedActor> actor = ArgumentCaptor.forClass(AuthenticatedActor.class);
        verify(requestPrescriptionService).requestRefill(command.capture(), actor.capture());
        assertEquals(prescriptionId, command.getValue().getOldPrescriptionId());
        assertEquals("Need refill", command.getValue().getPatientReason());
        assertEquals(PATIENT_ID, actor.getValue().getRoleId());
        assertEquals(AuthenticatedActor.Role.PATIENT, actor.getValue().getRole());
    }

    @Test
    public void updateOnlyMapsHttpDtoAndDelegatesOneUseCase() {
        // 1. Precondiciones
        authenticate(MEDIC_ID, "ROLE_MEDIC");
        final UUID requestId = UUID.randomUUID();
        final UpdateRequestPrescriptionDto dto = new UpdateRequestPrescriptionDto();
        dto.setStatus("REJECTED");
        dto.setDoctorNotes("Insufficient information");
        final RequestPrescription updated = request(requestId, RequestPrescriptionStatus.REJECTED);
        when(requestPrescriptionService.update(
                any(UpdateRequestPrescriptionCommand.class), any(AuthenticatedActor.class))).thenReturn(updated);

        // 2. Ejercitar la class under test
        final Response response = resource.updatePrescriptionRequest(requestId.toString(), dto);

        // 3. Postcondiciones
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        final ArgumentCaptor<UpdateRequestPrescriptionCommand> command =
                ArgumentCaptor.forClass(UpdateRequestPrescriptionCommand.class);
        final ArgumentCaptor<AuthenticatedActor> actor = ArgumentCaptor.forClass(AuthenticatedActor.class);
        verify(requestPrescriptionService).update(command.capture(), actor.capture());
        assertEquals(requestId, command.getValue().getRequestId());
        assertEquals(RequestPrescriptionStatus.REJECTED, command.getValue().getStatus());
        assertEquals("Insufficient information", command.getValue().getDoctorNotes());
        assertEquals(MEDIC_ID, actor.getValue().getRoleId());
    }

    @Test
    public void completedStatusUsesUnifiedFilterAndResponsePath() {
        // 1. Precondiciones
        authenticate(PATIENT_ID, "ROLE_PATIENT");
        final PaginatedResult<RequestPrescription> page =
                new PaginatedResult<>(List.of(), 0, 10, 1, 0);
        when(requestPrescriptionService.findAll(
                any(RequestPrescriptionFilter.class), any(AuthenticatedActor.class))).thenReturn(page);

        // 2. Ejercitar la class under test
        final Response response = resource.getPrescriptionRequests(
                PATIENT_ID.toString(), null, null, "COMPLETED", 1, 10);

        // 3. Postcondiciones
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        final ArgumentCaptor<RequestPrescriptionFilter> filter =
                ArgumentCaptor.forClass(RequestPrescriptionFilter.class);
        verify(requestPrescriptionService).findAll(filter.capture(), any(AuthenticatedActor.class));
        assertTrue(filter.getValue().isCompleted());
        assertEquals(PATIENT_ID, filter.getValue().getPatientId());
    }

    private void authenticate(final UUID roleId, final String authority) {
        final PawUserDetails principal = new PawUserDetails(
                roleId, "actor@example.com", "", List.of(new SimpleGrantedAuthority(authority)));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    private RequestPrescription request(final UUID id, final RequestPrescriptionStatus status) {
        final RequestPrescription request = new RequestPrescription();
        request.setId(id);
        request.setStatus(status);
        return request;
    }
}
