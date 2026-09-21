package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;

import javax.validation.ConstraintViolationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Provider
public class ApiConstraintViolationMapper implements ExceptionMapper<ConstraintViolationException> {

    @Context
    private UriInfo uriInfo;

    @Context
    private HttpHeaders httpHeaders;

    @Autowired
    private MessageSource messageSource;

    @Override
    public Response toResponse(final ConstraintViolationException exception) {
        final Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation -> fieldErrors.putIfAbsent(
                extractFieldName(violation.getPropertyPath().toString()),
                resolveMessage(violation.getMessage())
        ));

        final ApiErrorDto body = ApiErrorDto.of(
                422,
                "Unprocessable Content",
                "Validation failed.",
                fieldErrors
        ).withInstance(requestInstance());

        return Response.status(body.getStatus())
                .type(ApiThrowableMapper.PROBLEM_JSON)
                .header("Cache-Control", "no-store")
                .entity(body)
                .build();
    }

    private String extractFieldName(final String propertyPath) {
        if (propertyPath == null || propertyPath.isEmpty()) {
            return "form";
        }
        final int separator = propertyPath.lastIndexOf('.');
        return separator < 0 ? propertyPath : propertyPath.substring(separator + 1);
    }

    private String requestInstance() {
        try {
            return uriInfo == null ? null : uriInfo.getRequestUri().getPath();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String resolveMessage(final String message) {
        if (messageSource == null || message == null || message.length() < 3
                || message.charAt(0) != '{' || message.charAt(message.length() - 1) != '}') {
            return message;
        }
        final String key = message.substring(1, message.length() - 1);
        return messageSource.getMessage(key, null, message, requestLocale());
    }

    private Locale requestLocale() {
        if (httpHeaders != null) {
            final List<Locale> locales = httpHeaders.getAcceptableLanguages();
            if (locales != null && !locales.isEmpty()) {
                return locales.get(0);
            }
        }
        return Locale.forLanguageTag("es");
    }
}
