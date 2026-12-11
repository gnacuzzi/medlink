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

import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.actorIs;
import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.json;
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
        when(uriInfo.getBaseUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri("http://localhost/api/"));
        lenient().when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/prescription-requests"));
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void createReturnsLocationAndPendingRequest() {
        // 1. Precondiciones
        authenticate(PATIENT_ID, "ROLE_PATIENT");
        final UUID prescriptionId = UUID.randomUUID();
        final CreateRequestPrescriptionDto dto = new CreateRequestPrescriptionDto();
        dto.setOldPrescriptionId(prescriptionId.toString());
        dto.setPatientReason("Need refill");
        final RequestPrescription created = request(UUID.randomUUID(), RequestPrescriptionStatus.PENDING);
        created.setPatientReason("Need refill");
        when(requestPrescriptionService.requestRefill(
                argThat((CreateRequestPrescriptionCommand command) -> command != null
                        && prescriptionId.equals(command.getOldPrescriptionId())
                        && "Need refill".equals(command.getPatientReason())),
                actorIs(PATIENT_ID, AuthenticatedActor.Role.PATIENT))).thenReturn(created);

        // 2. Ejercitar la class under test
        final Response response = resource.createPrescriptionRequest(dto);

        // 3. Postcondiciones
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        assertEquals("http://localhost/api/prescription-requests/" + created.getId(), response.getLocation().toString());
        final String body = json(response.getEntity());
        assertTrue(body.contains("\"status\":\"PENDING\""));
        assertTrue(body.contains("\"patientReason\":\"Need refill\""));
    }

    @Test
    public void updateReturnsRejectedRequestAndNotes() {
        // 1. Precondiciones
        authenticate(MEDIC_ID, "ROLE_MEDIC");
        final UUID requestId = UUID.randomUUID();
        final UpdateRequestPrescriptionDto dto = new UpdateRequestPrescriptionDto();
        dto.setStatus("REJECTED");
        dto.setDoctorNotes("Insufficient information");
        final RequestPrescription updated = request(requestId, RequestPrescriptionStatus.REJECTED);
        updated.setDoctorNotes("Insufficient information");
        when(requestPrescriptionService.update(
                argThat((UpdateRequestPrescriptionCommand command) -> command != null
                        && requestId.equals(command.getRequestId()) && command.getStatus() == RequestPrescriptionStatus.REJECTED
                        && "Insufficient information".equals(command.getDoctorNotes())),
                actorIs(MEDIC_ID, AuthenticatedActor.Role.MEDIC), org.mockito.ArgumentMatchers.any())).thenReturn(updated);

        // 2. Ejercitar la class under test
        final Response response = resource.updatePrescriptionRequest(requestId.toString(), dto, "\"old\"");

        // 3. Postcondiciones
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        final String body = json(response.getEntity());
        assertTrue(body.contains("\"id\":\"" + requestId + "\""));
        assertTrue(body.contains("\"status\":\"REJECTED\""));
        assertTrue(body.contains("\"doctorNotes\":\"Insufficient information\""));
    }

    @Test
    public void completedStatusReturnsApprovedAndRejectedRequests() {
        // 1. Precondiciones
        authenticate(PATIENT_ID, "ROLE_PATIENT");
        final RequestPrescription approved = request(UUID.randomUUID(), RequestPrescriptionStatus.APPROVED);
        final RequestPrescription rejected = request(UUID.randomUUID(), RequestPrescriptionStatus.REJECTED);
        final PaginatedResult<RequestPrescription> page = new PaginatedResult<>(List.of(approved, rejected), 2, 10, 1, 1);
        when(requestPrescriptionService.findAll(
                argThat((RequestPrescriptionFilter filter) -> filter != null
                        && filter.isCompleted() && PATIENT_ID.equals(filter.getPatientId())),
                actorIs(PATIENT_ID, AuthenticatedActor.Role.PATIENT))).thenReturn(page);

        // 2. Ejercitar la class under test
        final Response response = resource.getPrescriptionRequests(
                PATIENT_ID.toString(), null, null, "COMPLETED", 1, 10);

        // 3. Postcondiciones
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals("2", response.getHeaderString("X-Total-Count"));
        final List<?> body = (List<?>) response.getEntity();
        assertEquals(2, body.size());
        assertTrue(json(body.get(0)).contains("\"status\":\"APPROVED\""));
        assertTrue(json(body.get(1)).contains("\"status\":\"REJECTED\""));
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
