package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;

import javax.annotation.Priority;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.ext.Provider;
import java.io.IOException;

/** Ensures Jersey-generated errors (404/405/406/415 included) use the API contract. */
@Provider
@Priority(Priorities.HEADER_DECORATOR)
public class ApiProblemResponseFilter implements ContainerResponseFilter {

    @Override
    public void filter(final ContainerRequestContext request,
                       final ContainerResponseContext response) throws IOException {
        if (response.getStatus() < 400) {
            return;
        }

        final String instance = request.getUriInfo().getRequestUri().getPath();
        final Object entity = response.getEntity();
        if (entity instanceof ApiErrorDto) {
            ((ApiErrorDto) entity).withInstance(instance);
        } else {
            response.setEntity(ApiProblemResponses.body(response.getStatus(), null, instance));
        }

        response.getHeaders().putSingle(HttpHeaders.CONTENT_TYPE, ApiProblemResponses.PROBLEM_JSON);
        response.getHeaders().putSingle(HttpHeaders.CACHE_CONTROL, "no-store");
        if (response.getStatus() == 401 && !response.getHeaders().containsKey(HttpHeaders.WWW_AUTHENTICATE)) {
            response.getHeaders().putSingle(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
    }
}
