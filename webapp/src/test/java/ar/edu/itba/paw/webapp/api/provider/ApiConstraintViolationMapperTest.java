package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import org.junit.Before;
import org.junit.Test;
import org.springframework.context.support.StaticMessageSource;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.Path;
import javax.ws.rs.core.Response;
import java.util.Collections;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ApiConstraintViolationMapperTest {

    private ApiConstraintViolationMapper mapper;

    @Before
    public void setUp() {
        mapper = new ApiConstraintViolationMapper();
    }

    @Test
    public void testMapsNestedConstraintPathToInputField() {
        // 1. Precondiciones
        final ConstraintViolation<?> violation = violation("createMedic.arg0.repeatPassword", "Passwords must match");
        final ConstraintViolationException exception = new ConstraintViolationException(
                Collections.singleton(violation)
        );

        // 2. Ejercitar la clase bajo prueba
        final Response response = mapper.toResponse(exception);

        // 3. Postcondiciones
        final ApiErrorDto error = (ApiErrorDto) response.getEntity();
        assertEquals(422, response.getStatus());
        assertEquals("repeatPassword", error.getErrors().get(0).getField());
        assertEquals("Passwords must match", error.getErrors().get(0).getMessage());
    }

    @Test
    public void testMapsSimpleConstraintPathToInputField() {
        // 1. Precondiciones
        final ConstraintViolation<?> violation = violation("email", "Email is invalid");
        final ConstraintViolationException exception = new ConstraintViolationException(
                Collections.singleton(violation)
        );

        // 2. Ejercitar la clase bajo prueba
        final Response response = mapper.toResponse(exception);

        // 3. Postcondiciones
        final ApiErrorDto error = (ApiErrorDto) response.getEntity();
        assertEquals("email", error.getErrors().get(0).getField());
        assertEquals("Email is invalid", error.getErrors().get(0).getMessage());
    }

    @Test
    public void testResolvesMessageTemplateForDefaultSpanishLocale() throws Exception {
        // 1. Precondiciones
        final StaticMessageSource messageSource = new StaticMessageSource();
        messageSource.addMessage("patientForm.mobile.invalid", Locale.forLanguageTag("es"), "Teléfono inválido");
        final java.lang.reflect.Field messageSourceField = ApiConstraintViolationMapper.class
                .getDeclaredField("messageSource");
        messageSourceField.setAccessible(true);
        messageSourceField.set(mapper, messageSource);
        final ConstraintViolation<?> violation = violation(
                "createMedic.arg0.mobile",
                "{patientForm.mobile.invalid}"
        );
        final ConstraintViolationException exception = new ConstraintViolationException(
                Collections.singleton(violation)
        );

        // 2. Ejercitar la clase bajo prueba
        final Response response = mapper.toResponse(exception);

        // 3. Postcondiciones
        final ApiErrorDto error = (ApiErrorDto) response.getEntity();
        assertEquals("Teléfono inválido", error.getErrors().get(0).getMessage());
    }

    private ConstraintViolation<?> violation(final String propertyPath, final String message) {
        final ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        final Path path = mock(Path.class);
        when(path.toString()).thenReturn(propertyPath);
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn(message);
        return violation;
    }
}
