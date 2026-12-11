package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreatePrescriptionCommand;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreatePrescriptionDto;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.actorIs;
import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.json;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PrescriptionResourceTest {

    private static final UUID MEDIC_ID = UUID.randomUUID();

    @Mock private PrescriptionService prescriptionService;
    @Mock private UriInfo uriInfo;
    private PrescriptionResource resource;

    @Before
    public void setUp() throws Exception {
        resource = new PrescriptionResource(prescriptionService);
        final Field uriInfoField = PrescriptionResource.class.getDeclaredField("uriInfo");
        uriInfoField.setAccessible(true);
        uriInfoField.set(resource, uriInfo);
        when(uriInfo.getBaseUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri("http://localhost/api/"));
        lenient().when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/prescriptions"));
        final PawUserDetails principal = new PawUserDetails(
                MEDIC_ID, "medic@example.com", "",
                List.of(new SimpleGrantedAuthority("ROLE_MEDIC")));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void createReturnsLocationAndPrescriptionForMappedRequest() {
        // 1. Precondiciones
        final UUID patientId = UUID.randomUUID();
        final UUID appointmentId = UUID.randomUUID();
        final UUID fileId = UUID.randomUUID();
        final CreatePrescriptionDto dto = new CreatePrescriptionDto();
        dto.setPatientId(patientId.toString());
        dto.setMedicId(MEDIC_ID.toString());
        dto.setAppointmentId(appointmentId.toString());
        dto.setDescription("Take one tablet");
        dto.setFrequency("Once a day");
        dto.setFileIds(List.of(fileId.toString()));
        final Prescription created = new Prescription();
        created.setId(UUID.randomUUID());
        created.setDescription("Take one tablet");
        created.setFrequency("Once a day");
        when(prescriptionService.create(argThat((CreatePrescriptionCommand command) -> command != null
                        && patientId.equals(command.getPatientId()) && MEDIC_ID.equals(command.getMedicId())
                        && appointmentId.equals(command.getAppointmentId()) && List.of(fileId).equals(command.getFileIds())
                        && "Take one tablet".equals(command.getDescription()) && "Once a day".equals(command.getFrequency())),
                actorIs(MEDIC_ID, AuthenticatedActor.Role.MEDIC))).thenReturn(created);

        // 2. Ejercitar la class under test
        final Response response = resource.createPrescription(dto);

        // 3. Postcondiciones
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        assertEquals("http://localhost/api/prescriptions/" + created.getId(), response.getLocation().toString());
        final String body = json(response.getEntity());
        assertTrue(body.contains("\"description\":\"Take one tablet\""));
        assertTrue(body.contains("\"frequency\":\"Once a day\""));
    }

    @Test
    public void createRejectsMalformedFileId() {
        // 1. Precondiciones
        final CreatePrescriptionDto dto = new CreatePrescriptionDto();
        dto.setPatientId(UUID.randomUUID().toString());
        dto.setDescription("Take one tablet");
        dto.setFrequency("Once a day");
        dto.setFileIds(List.of("invalid"));

        // 2. Ejercitar la class under test
        assertThrows(InvalidParameterException.class, () -> resource.createPrescription(dto));

    }
}
