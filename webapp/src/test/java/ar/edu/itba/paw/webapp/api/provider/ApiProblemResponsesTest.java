package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.Response;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
        final HttpServletRequest request = mock(HttpServletRequest.class);
        final HttpServletResponse response = mock(HttpServletResponse.class);
        final StringWriter output = new StringWriter();
        when(request.getRequestURI()).thenReturn("/api/exams");
        when(response.getWriter()).thenReturn(new PrintWriter(output));

        ApiProblemResponses.writeServletProblem(request, response, 401);

        verify(response).setStatus(401);
        verify(response).setContentType(ApiProblemResponses.PROBLEM_JSON);
        verify(response).setHeader("WWW-Authenticate", "Bearer");
        verify(response).setHeader("Cache-Control", "no-store");
        assertTrue(output.toString().contains("\"title\":\"Unauthorized\""));
        assertTrue(output.toString().contains("\"detail\":"));
        assertTrue(output.toString().contains("\"instance\":\"/api/exams\""));
    }

    @Test
    public void forbiddenIsDistinctFromUnauthenticatedAndDoesNotChallenge() throws Exception {
        final HttpServletRequest request = mock(HttpServletRequest.class);
        final HttpServletResponse response = mock(HttpServletResponse.class);
        final StringWriter output = new StringWriter();
        when(request.getRequestURI()).thenReturn("/api/exams");
        when(response.getWriter()).thenReturn(new PrintWriter(output));

        ApiProblemResponses.writeServletProblem(request, response, 403);

        verify(response).setStatus(403);
        verify(response, org.mockito.Mockito.never()).setHeader("WWW-Authenticate", "Bearer");
        assertTrue(output.toString().contains("\"title\":\"Forbidden\""));
        assertTrue(output.toString().contains("\"status\":403"));
    }
}
