package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.webapp.api.dto.ApiDescriptorDto;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.Path;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.lang.reflect.Field;
import java.net.URI;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ApiRootResourceTest {

    private static final URI API_BASE_URI = URI.create("http://localhost:8080/paw2025b-09/api/");

    @Mock
    private UriInfo uriInfo;

    private ApiRootResource resource;

    @Before
    public void setUp() throws Exception {
        resource = new ApiRootResource();
        final Field uriInfoField = ApiRootResource.class.getDeclaredField("uriInfo");
        uriInfoField.setAccessible(true);
        uriInfoField.set(resource, uriInfo);
        when(uriInfo.getBaseUri()).thenReturn(API_BASE_URI);
        when(uriInfo.getBaseUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri(API_BASE_URI));
    }

    @Test
    public void descriptorPublishesEveryResourceLinkUnderTheApiContextPath() {
        // 1. Precondiciones definidas en setUp

        // 2. Una única invocación al resource bajo prueba
        final Response response = resource.getDescriptor();

        // 3. Postcondiciones
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertTrue(response.getEntity() instanceof ApiDescriptorDto);

        final ApiDescriptorDto descriptor = (ApiDescriptorDto) response.getEntity();
        assertEquals("Medlink API", descriptor.getName());
        assertEquals(API_BASE_URI, descriptor.getLinks().getSelf());
        assertResourceLink(descriptor.getLinks().getFiles(), FileResource.class);
        assertResourceLink(descriptor.getLinks().getPatients(), PatientResource.class);
        assertResourceLink(descriptor.getLinks().getMedics(), MedicResource.class);
        assertResourceLink(descriptor.getLinks().getAppointments(), AppointmentResource.class);
        assertResourceLink(descriptor.getLinks().getExams(), ExamResource.class);
        assertResourceLink(descriptor.getLinks().getPrescriptions(), PrescriptionResource.class);
        assertResourceLink(descriptor.getLinks().getPrescriptionRequests(), RequestPrescriptionResource.class);
        assertResourceLink(descriptor.getLinks().getSchedules(), ScheduleResource.class);
        assertResourceLink(descriptor.getLinks().getTokens(), AuthApiResource.class);
    }

    private void assertResourceLink(final URI link, final Class<?> resourceType) {
        final Path path = resourceType.getAnnotation(Path.class);
        assertNotNull(path);
        assertNotNull(link);
        assertEquals(API_BASE_URI.resolve(path.value()), link);
        assertTrue(link.getPath().startsWith("/paw2025b-09/api/"));
    }
}
