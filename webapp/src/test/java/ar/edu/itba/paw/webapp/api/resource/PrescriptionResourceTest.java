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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verifyZeroInteractions;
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
        when(uriInfo.getBaseUriBuilder()).thenReturn(UriBuilder.fromUri("http://localhost/api/"));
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
    public void createOnlyMapsHttpDtoAndDelegatesOneUseCase() {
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
        when(prescriptionService.create(any(CreatePrescriptionCommand.class), any(AuthenticatedActor.class)))
                .thenReturn(created);

        // 2. Ejercitar la class under test
        final Response response = resource.createPrescription(dto);

        // 3. Postcondiciones
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        final ArgumentCaptor<CreatePrescriptionCommand> command =
                ArgumentCaptor.forClass(CreatePrescriptionCommand.class);
        final ArgumentCaptor<AuthenticatedActor> actor = ArgumentCaptor.forClass(AuthenticatedActor.class);
        verify(prescriptionService).create(command.capture(), actor.capture());
        assertEquals(patientId, command.getValue().getPatientId());
        assertEquals(appointmentId, command.getValue().getAppointmentId());
        assertEquals(List.of(fileId), command.getValue().getFileIds());
        assertEquals(MEDIC_ID, actor.getValue().getRoleId());
        assertEquals(AuthenticatedActor.Role.MEDIC, actor.getValue().getRole());
    }

    @Test
    public void createRejectsInvalidFileIdBeforeCallingService() {
        // 1. Precondiciones
        final CreatePrescriptionDto dto = new CreatePrescriptionDto();
        dto.setPatientId(UUID.randomUUID().toString());
        dto.setDescription("Take one tablet");
        dto.setFrequency("Once a day");
        dto.setFileIds(List.of("invalid"));

        // 2. Ejercitar la class under test
        assertThrows(InvalidParameterException.class, () -> resource.createPrescription(dto));

        // 3. Postcondiciones
        verifyZeroInteractions(prescriptionService);
    }
}
