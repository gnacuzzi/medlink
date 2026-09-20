package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.PatientStats;
import ar.edu.itba.paw.webapp.api.dto.PatientStatsDto;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PatientResourceTest {

    private static final UUID PATIENT_ID = UUID.fromString("1c71bb6e-e700-4d51-8c5d-66641341744c");

    @Mock
    private PatientService patientService;
    @Mock
    private AppointmentService appointmentService;
    @Mock
    private UriInfo uriInfo;

    private PatientResource resource;

    @Before
    public void setUp() throws Exception {
        resource = new PatientResource(patientService, appointmentService);
        final Field uriInfoField = PatientResource.class.getDeclaredField("uriInfo");
        uriInfoField.setAccessible(true);
        uriInfoField.set(resource, uriInfo);
        when(uriInfo.getBaseUriBuilder()).thenReturn(UriBuilder.fromUri("http://localhost/api/"));
    }

    @Test
    public void getPatientStatsDelegatesToSingleServiceOperation() {
        when(patientService.getStats(PATIENT_ID)).thenReturn(new PatientStats(4, 3, 2, 1));

        final Response response = resource.getPatientStats(PATIENT_ID.toString());

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity() instanceof PatientStatsDto);
        verify(patientService).getStats(PATIENT_ID);
    }
}
