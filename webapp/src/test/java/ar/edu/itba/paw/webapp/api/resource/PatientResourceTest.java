package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.DirectoryService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.PatientStats;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.webapp.api.dto.PatientStatsDto;
import ar.edu.itba.paw.webapp.api.dto.PatientDto;
import ar.edu.itba.paw.webapp.api.dto.PatientSummaryDto;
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

import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.lang.reflect.Field;
import java.util.UUID;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.json;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;

@RunWith(MockitoJUnitRunner.class)
public class PatientResourceTest {

    private static final UUID PATIENT_ID = UUID.fromString("1c71bb6e-e700-4d51-8c5d-66641341744c");
    private static final UUID MEDIC_ID = UUID.fromString("2c71bb6e-e700-4d51-8c5d-66641341744c");

    @Mock
    private PatientService patientService;
    @Mock
    private DirectoryService directoryService;
    @Mock
    private Request request;
    @Mock
    private UriInfo uriInfo;

    private PatientResource resource;

    @Before
    public void setUp() throws Exception {
        resource = new PatientResource(patientService, directoryService);
        final Field uriInfoField = PatientResource.class.getDeclaredField("uriInfo");
        uriInfoField.setAccessible(true);
        uriInfoField.set(resource, uriInfo);
        when(uriInfo.getBaseUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri("http://localhost/api/"));
        lenient().when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/patients"));
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void getPatientStatsReturnsCountsAndSelfLink() {
        when(patientService.getStats(PATIENT_ID)).thenReturn(new PatientStats(4, 3, 2, 1));

        final Response response = resource.getPatientStats(PATIENT_ID.toString());

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity() instanceof PatientStatsDto);
        final String body = json(response.getEntity());
        assertTrue(body.contains("\"uniqueMedicsCount\":4"));
        assertTrue(body.contains("\"upcomingAppointmentsCount\":3"));
        assertTrue(body.contains("http://localhost/api/patients/" + PATIENT_ID + "/stats"));
    }

    @Test
    public void getPatientsUsesTheReducedCollectionRepresentation() {
        final Patient patient = org.mockito.Mockito.mock(Patient.class);
        when(patient.getId()).thenReturn(PATIENT_ID);
        when(patient.getFirstName()).thenReturn("Pat");
        when(patient.getLastName()).thenReturn("Ient");
        when(directoryService.findPatients(any())).thenReturn(new PaginatedResult<>(List.of(patient), 1, 10, 1, 1));

        final Response response = resource.getPatients(null, null, null, null, null, 1, 10);

        final List<?> patients = (List<?>) response.getEntity();
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(patients.get(0) instanceof PatientSummaryDto);
    }

    @Test
    public void getPatientsFiltersByName() {
        final Patient patient = org.mockito.Mockito.mock(Patient.class);
        when(patient.getId()).thenReturn(PATIENT_ID);
        when(patient.getFirstName()).thenReturn("Pat");
        when(patient.getLastName()).thenReturn("Ient");
        when(directoryService.findPatients(argThat(filter -> filter != null && "pat ie".equals(filter.getName()))))
                .thenReturn(new PaginatedResult<>(List.of(patient), 1, 10, 1, 1));

        final Response response = resource.getPatients(null, "pat ie", null, null, null, 1, 10);

        final List<?> patients = (List<?>) response.getEntity();
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(1, patients.size());
        assertTrue(patients.get(0) instanceof PatientSummaryDto);
    }

    @Test
    public void unrelatedMedicGetsOnlyPatientSummary() {
        authenticateMedic();
        final Patient patient = patient();
        when(patientService.findById(PATIENT_ID)).thenReturn(Optional.of(patient));

        final Response response = resource.getPatient(PATIENT_ID.toString(), request);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity() instanceof PatientSummaryDto);
    }

    @Test
    public void relatedMedicGetsFullPatientDetail() {
        authenticateMedic();
        final Patient patient = patient();
        when(patientService.findById(PATIENT_ID)).thenReturn(Optional.of(patient));
        when(patientService.canViewSensitiveData(PATIENT_ID, AuthenticatedActor.Role.MEDIC, MEDIC_ID,
                "medic@example.com")).thenReturn(true);

        final Response response = resource.getPatient(PATIENT_ID.toString(), request);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity() instanceof PatientDto);
    }

    @Test
    public void newAppointmentInvalidatesReducedPatientRepresentation() {
        authenticateMedic();
        final Patient patient = patient();
        when(patientService.findById(PATIENT_ID)).thenReturn(Optional.of(patient));

        final Response reducedResponse = resource.getPatient(PATIENT_ID.toString(), request);
        final EntityTag reducedTag = reducedResponse.getEntityTag();
        when(patientService.canViewSensitiveData(PATIENT_ID, AuthenticatedActor.Role.MEDIC, MEDIC_ID,
                "medic@example.com")).thenReturn(true);

        final Response detailedResponse = resource.getPatient(PATIENT_ID.toString(), request);

        assertEquals(Response.Status.OK.getStatusCode(), detailedResponse.getStatus());
        assertTrue(detailedResponse.getEntity() instanceof PatientDto);
        assertNotEquals(reducedTag, detailedResponse.getEntityTag());
    }

    private Patient patient() {
        final Patient patient = org.mockito.Mockito.mock(Patient.class);
        when(patient.getId()).thenReturn(PATIENT_ID);
        when(patient.getFirstName()).thenReturn("Pat");
        when(patient.getLastName()).thenReturn("Ient");
        when(patient.getUpdatedAt()).thenReturn(LocalDateTime.of(2026, 9, 23, 12, 0));
        return patient;
    }

    private void authenticateMedic() {
        final PawUserDetails principal = new PawUserDetails(
                MEDIC_ID,
                "medic@example.com",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_MEDIC"))
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }
}
