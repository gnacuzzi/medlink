package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.GenericRuntimeException;
import ar.edu.itba.paw.model.exceptions.ScheduleConflictException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.validation.ConstraintViolationException;
import javax.validation.Path;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.Map;

@Provider
public class ApiThrowableMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiThrowableMapper.class);

    @Override
    public Response toResponse(final Throwable exception) {
        if (exception instanceof ApiValidationException) {
            final ApiValidationException validationException = (ApiValidationException) exception;
            return Response.status(422)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ApiErrorDto.of(
                            422,
                            "Unprocessable Content",
                            validationException.getMessage(),
                            validationException.getFieldErrors()
                    ))
                    .build();
        }

        if (exception instanceof ConflictException) {
            final ConflictException conflictException = (ConflictException) exception;
            return Response.status(conflictException.getStatusCode())
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ApiErrorDto.of(
                            conflictException.getStatusCode(),
                            Response.Status.fromStatusCode(conflictException.getStatusCode()).getReasonPhrase(),
                            conflictException.getMessage()
                    ))
                    .build();
        }

        if (exception instanceof ScheduleConflictException) {
            return Response.status(Response.Status.CONFLICT)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ApiErrorDto.of(409, "Conflict", exception.getMessage()))
                    .build();
        }

        if (exception instanceof GenericRuntimeException) {
            final GenericRuntimeException genericException = (GenericRuntimeException) exception;
            return Response.status(genericException.getStatusCode())
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ApiErrorDto.of(
                            genericException.getStatusCode(),
                            Response.Status.fromStatusCode(genericException.getStatusCode()).getReasonPhrase(),
                            genericException.getMessage()
                    ))
                    .build();
        }

        if (exception instanceof ConstraintViolationException) {
            final ConstraintViolationException validationException = (ConstraintViolationException) exception;
            final Map<String, String> fieldErrors = new LinkedHashMap<>();

            validationException.getConstraintViolations().forEach(violation -> {
                final String fieldName = extractFieldName(violation.getPropertyPath());
                fieldErrors.putIfAbsent(fieldName, violation.getMessage());
            });

            return Response.status(422)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ApiErrorDto.of(
                            422,
                            "Unprocessable Content",
                            "Validation failed.",
                            fieldErrors
                    ))
                    .build();
        }

        if (exception instanceof WebApplicationException) {
            final WebApplicationException webException = (WebApplicationException) exception;
            final Response source = webException.getResponse();
            if (source.hasEntity()) {
                return source;
            }

            final int status = source.getStatus();
            return Response.status(status)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ApiErrorDto.of(
                            status,
                            source.getStatusInfo().getReasonPhrase(),
                            status >= 500 ? "An unexpected error occurred." : null
                    ))
                    .build();
        }

        LOGGER.error("Unhandled API exception", exception);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(ApiErrorDto.of(500, "Internal Server Error", "An unexpected error occurred."))
                .build();
    }

    private String extractFieldName(final Path propertyPath) {
        String fieldName = "form";

        for (Path.Node node : propertyPath) {
            final String nodeName = node.getName();
            if (nodeName == null || nodeName.isEmpty()) {
                continue;
            }
            fieldName = nodeName;
        }

        return fieldName;
    }
}
