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
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ApiProblemResponseFilterTest {

    private ApiProblemResponseFilter filter;
    private ContainerRequestContext request;
    private ContainerResponseContext response;
    private MultivaluedMap<String, Object> headers;
    private Object entity;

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
        when(response.getEntity()).thenAnswer(invocation -> entity);
        doAnswer(invocation -> {
            entity = invocation.getArgument(0);
            return null;
        }).when(response).setEntity(nullable(Object.class));
    }

    @Test
    public void normalizesFrameworkErrorsWithoutLeakingTheirEntity() throws Exception {
        when(response.getStatus()).thenReturn(404);
        entity = "container-specific error page";

        filter.filter(request, response);

        final ApiErrorDto problem = (ApiErrorDto) response.getEntity();
        assertEquals(404, problem.getStatus());
        assertEquals("/api/missing", problem.getInstance());
        assertFalse(problem.getDetail().contains("container"));
        assertEquals(ApiProblemResponses.PROBLEM_JSON, headers.getFirst("Content-Type"));
        assertEquals("no-store", headers.getFirst("Cache-Control"));
    }

    @Test
    public void doesNotChangeSuccessfulResponses() throws Exception {
        when(response.getStatus()).thenReturn(200);
        entity = "successful payload";
        headers.putSingle("Cache-Control", "private");

        filter.filter(request, response);

        assertEquals("successful payload", response.getEntity());
        assertEquals("private", headers.getFirst("Cache-Control"));
    }
}
