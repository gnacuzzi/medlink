package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import javax.ws.rs.core.Response;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ApiProblemResponsesTest {

    @Test
    public void responseContainsTheCompleteProblemContract() {
        final Response response = ApiProblemResponses.response(404, "Exam not found.", null);

        final ApiErrorDto body = (ApiErrorDto) response.getEntity();
        assertEquals(404, response.getStatus());
        assertEquals(ApiProblemResponses.PROBLEM_JSON, response.getMediaType().toString());
        assertEquals("no-store", response.getHeaderString("Cache-Control"));
        assertEquals("about:blank", body.getType());
        assertEquals("Not Found", body.getTitle());
        assertEquals(404, body.getStatus());
        assertEquals("Exam not found.", body.getDetail());
    }

    @Test
    public void serverErrorsNeverExposeTheOriginalMessage() {
        final ApiErrorDto body = ApiProblemResponses.body(
                500, "jdbc:postgresql://secret-host/private", "/api/exams");

        assertEquals("An unexpected error occurred.", body.getDetail());
        assertEquals("/api/exams", body.getInstance());
        assertFalse(ApiProblemResponses.toJson(body).contains("secret-host"));
    }

    @Test
    public void securityErrorsUseTheSameJsonShapeAndAuthenticationHeaders() throws Exception {
        final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/exams");
        final MockHttpServletResponse response = new MockHttpServletResponse();

        ApiProblemResponses.writeServletProblem(request, response, 401);

        assertEquals(401, response.getStatus());
        assertTrue(response.getContentType().startsWith(ApiProblemResponses.PROBLEM_JSON));
        assertEquals("Bearer", response.getHeader("WWW-Authenticate"));
        assertEquals("no-store", response.getHeader("Cache-Control"));
        assertTrue(response.getContentAsString().contains("\"title\":\"Unauthorized\""));
        assertTrue(response.getContentAsString().contains("\"detail\":"));
        assertTrue(response.getContentAsString().contains("\"instance\":\"/api/exams\""));
    }

    @Test
    public void forbiddenIsDistinctFromUnauthenticatedAndDoesNotChallenge() throws Exception {
        final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/exams");
        final MockHttpServletResponse response = new MockHttpServletResponse();

        ApiProblemResponses.writeServletProblem(request, response, 403);

        assertEquals(403, response.getStatus());
        assertFalse(response.containsHeader("WWW-Authenticate"));
        assertTrue(response.getContentAsString().contains("\"title\":\"Forbidden\""));
        assertTrue(response.getContentAsString().contains("\"status\":403"));
    }
}
