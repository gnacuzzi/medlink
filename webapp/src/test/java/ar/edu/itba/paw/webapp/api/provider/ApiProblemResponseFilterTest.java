package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.UriInfo;
import java.net.URI;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ApiProblemResponseFilterTest {

    private ApiProblemResponseFilter filter;
    private ContainerRequestContext request;
    private ContainerResponseContext response;
    private MultivaluedMap<String, Object> headers;

    @Before
    public void setUp() {
        filter = new ApiProblemResponseFilter();
        request = mock(ContainerRequestContext.class);
        response = mock(ContainerResponseContext.class);
        headers = new MultivaluedHashMap<>();
        final UriInfo uriInfo = mock(UriInfo.class);
        when(request.getUriInfo()).thenReturn(uriInfo);
        when(uriInfo.getRequestUri()).thenReturn(URI.create("http://localhost/api/missing"));
        when(response.getHeaders()).thenReturn(headers);
    }

    @Test
    public void normalizesFrameworkErrorsWithoutLeakingTheirEntity() throws Exception {
        when(response.getStatus()).thenReturn(404);
        when(response.getEntity()).thenReturn("container-specific error page");

        filter.filter(request, response);

        verify(response).setEntity(org.mockito.ArgumentMatchers.argThat(entity -> {
            final ApiErrorDto problem = (ApiErrorDto) entity;
            return problem.getStatus() == 404
                    && "/api/missing".equals(problem.getInstance())
                    && !problem.getDetail().contains("container");
        }));
        assertEquals(ApiProblemResponses.PROBLEM_JSON, headers.getFirst("Content-Type"));
        assertEquals("no-store", headers.getFirst("Cache-Control"));
    }

    @Test
    public void doesNotChangeSuccessfulResponses() throws Exception {
        when(response.getStatus()).thenReturn(200);

        filter.filter(request, response);

        verify(response, never()).setEntity(org.mockito.ArgumentMatchers.any());
    }
}
