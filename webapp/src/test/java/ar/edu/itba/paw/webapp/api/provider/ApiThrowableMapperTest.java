package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.InvalidCredentialsException;
import ar.edu.itba.paw.model.exceptions.DataInconsistencyException;
import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.Response;
import javax.ws.rs.BadRequestException;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ApiThrowableMapperTest {

    private ApiThrowableMapper mapper;

    @Before
    public void setUp() {
        mapper = new ApiThrowableMapper();
    }

    @Test
    public void testFieldConflictIncludesStructuredFieldError() {
        // 1. Precondiciones
        final Map<String, String> fieldErrors = new LinkedHashMap<>();
        fieldErrors.put("email", "alreadyExists");
        fieldErrors.put("mobile", "alreadyExists");
        final ConflictException exception = new ConflictException(fieldErrors, "Unique fields already exist");

        // 2. Ejercitar la clase bajo prueba
        final Response response = mapper.toResponse(exception);

        // 3. Postcondiciones
        final ApiErrorDto error = (ApiErrorDto) response.getEntity();
        assertEquals(409, response.getStatus());
        assertEquals("email", error.getErrors().get(0).getField());
        assertEquals("alreadyExists", error.getErrors().get(0).getMessage());
        assertEquals("mobile", error.getErrors().get(1).getField());
        assertEquals("alreadyExists", error.getErrors().get(1).getMessage());
    }

    @Test
    public void testGeneralConflictDoesNotIncludeFieldErrors() {
        // 1. Precondiciones
        final ConflictException exception = new ConflictException("Conflict without a field");

        // 2. Ejercitar la clase bajo prueba
        final Response response = mapper.toResponse(exception);

        // 3. Postcondiciones
        final ApiErrorDto error = (ApiErrorDto) response.getEntity();
        assertEquals(409, response.getStatus());
        assertEquals("Conflict without a field", error.getDetail());
        assertNull(error.getErrors());
    }

    @Test
    public void testInvalidCredentialsUseProblemContractAndAuthenticationHeaders() {
        // 1. Precondiciones
        final InvalidCredentialsException exception = new InvalidCredentialsException();

        // 2. Ejercitar la clase bajo prueba
        final Response response = mapper.toResponse(exception);

        // 3. Postcondiciones
        assertEquals(401, response.getStatus());
        assertEquals("Bearer", response.getHeaderString("WWW-Authenticate"));
        assertEquals("no-store", response.getHeaderString("Cache-Control"));
        assertEquals(ApiThrowableMapper.PROBLEM_JSON, response.getMediaType().toString());
    }

    @Test
    public void testJaxRsErrorsDiscardForeignEntities() {
        final Response response = mapper.toResponse(new BadRequestException(
                Response.status(400).entity("Jersey internal detail").build()));

        final ApiErrorDto error = (ApiErrorDto) response.getEntity();
        assertEquals(400, response.getStatus());
        assertEquals("The request is invalid.", error.getDetail());
        assertEquals(ApiThrowableMapper.PROBLEM_JSON, response.getMediaType().toString());
    }

    @Test
    public void testDataInconsistencyIsAnOpaqueServerError() {
        final Response response = mapper.toResponse(
                new DataInconsistencyException("Database relation is missing"));

        final ApiErrorDto error = (ApiErrorDto) response.getEntity();
        assertEquals(500, response.getStatus());
        assertEquals("An unexpected error occurred.", error.getDetail());
    }
}
