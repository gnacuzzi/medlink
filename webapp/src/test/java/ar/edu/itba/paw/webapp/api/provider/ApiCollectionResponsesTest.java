package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.model.PaginatedResult;
import org.junit.Test;

import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ApiCollectionResponsesTest {

    @Test
    public void paginationLinksPreserveFiltersAndReplaceOnlyPagination() {
        final UriInfo uriInfo = mock(UriInfo.class);
        when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri(
                "http://localhost/api/exams?patientId=patient-1&status=PENDING&page=2&pageSize=50"));
        final PaginatedResult<String> result = new PaginatedResult<>(
                Collections.singletonList("exam"), 160, 50, 2, 4);

        final String links = ApiCollectionResponses.paginationLinks(result, uriInfo);

        assertTrue(links.contains("patientId=patient-1"));
        assertTrue(links.contains("status=PENDING"));
        assertTrue(links.contains("page=1"));
        assertTrue(links.contains("page=3"));
        assertTrue(links.contains("page=4"));
        assertTrue(links.contains("pageSize=50"));
        assertFalse(links.contains("page=2&page=2"));
    }

    @Test
    public void emptyCollectionHasOnlyCanonicalSelfLink() {
        final UriInfo uriInfo = mock(UriInfo.class);
        when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/medics?specialty=cardiology&page=9"));
        final PaginatedResult<String> result = new PaginatedResult<>(
                Collections.emptyList(), 0, 10, 9, 0);

        final String links = ApiCollectionResponses.paginationLinks(result, uriInfo);

        assertEquals("<http://localhost/api/medics?specialty=cardiology&pageSize=10&page=1>; rel=\"self\"", links);
    }
}
