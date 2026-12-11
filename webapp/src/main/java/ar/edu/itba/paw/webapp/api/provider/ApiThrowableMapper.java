package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import ar.edu.itba.paw.webapp.api.dto.ApiFieldErrorDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.DataInconsistencyException;
import ar.edu.itba.paw.model.exceptions.GenericRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.validation.ConstraintViolationException;
import javax.validation.Path;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.ArrayList;
import java.util.List;

@Provider
public class ApiThrowableMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiThrowableMapper.class);

    public static final String PROBLEM_JSON = ApiProblemResponses.PROBLEM_JSON;

    @Override
    public Response toResponse(final Throwable exception) {
        if (exception instanceof DataInconsistencyException) {
            LOGGER.error("Internal API data inconsistency", exception);
            return problem(ApiProblemResponses.body(
                    500, null, null
            ));
        }

        if (exception instanceof ApiValidationException) {
            final ApiValidationException validationException = (ApiValidationException) exception;
            return problem(ApiErrorDto.of(
                    422,
                    "Unprocessable Content",
                    validationException.getMessage(),
                    validationException.getFieldErrors()
            ));
        }

        if (exception instanceof ConflictException) {
            final ConflictException conflictException = (ConflictException) exception;
            if (!conflictException.getFieldErrors().isEmpty()) {
                return problem(ApiErrorDto.of(
                        conflictException.getStatusCode(),
                        Response.Status.fromStatusCode(conflictException.getStatusCode()).getReasonPhrase(),
                        conflictException.getMessage(),
                        conflictException.getFieldErrors()
                ));
            }
            return problem(ApiErrorDto.of(
                    conflictException.getStatusCode(),
                    Response.Status.fromStatusCode(conflictException.getStatusCode()).getReasonPhrase(),
                    conflictException.getMessage()
            ));
        }

        if (exception instanceof GenericRuntimeException) {
            final GenericRuntimeException genericException = (GenericRuntimeException) exception;
            final Response.Status status = Response.Status.fromStatusCode(genericException.getStatusCode());
            final Response response = problem(ApiErrorDto.of(
                    genericException.getStatusCode(),
                    status == null ? "HTTP Error" : status.getReasonPhrase(),
                    ApiProblemResponses.safeDetail(genericException.getStatusCode(), genericException.getMessage())
            ));
            if (genericException.getStatusCode() == Response.Status.UNAUTHORIZED.getStatusCode()) {
                return Response.fromResponse(response)
                        .header("WWW-Authenticate", "Bearer")
                        .build();
            }
            return response;
        }

        if (exception instanceof ConstraintViolationException) {
            final ConstraintViolationException validationException = (ConstraintViolationException) exception;
            final List<ApiFieldErrorDto> fieldErrors = new ArrayList<>();

            validationException.getConstraintViolations().forEach(violation -> {
                final String fieldName = extractFieldName(violation.getPropertyPath());
                fieldErrors.add(ApiFieldErrorDto.of(fieldName, violation.getMessage()));
            });

            return problem(ApiErrorDto.withErrors(
                    422,
                    "Unprocessable Content",
                    "Validation failed.",
                    fieldErrors
            ));
        }

        if (exception instanceof WebApplicationException) {
            final Response source = ((WebApplicationException) exception).getResponse();
            final int status = source.getStatus();
            final Response problem = problem(ApiErrorDto.of(
                    status,
                    source.getStatusInfo().getReasonPhrase(),
                    ApiProblemResponses.safeDetail(status, null)
            ));
            final Response.ResponseBuilder builder = Response.fromResponse(problem);
            copyHeader(source, builder, "Allow");
            copyHeader(source, builder, "WWW-Authenticate");
            return builder.build();
        }

        LOGGER.error("Unhandled API exception", exception);
        return problem(ApiErrorDto.of(500, "Internal Server Error", "An unexpected error occurred."));
    }

    private Response problem(final ApiErrorDto body) {
        return Response.status(body.getStatus())
                .type(PROBLEM_JSON)
                .header("Cache-Control", "no-store")
                .entity(body)
                .build();
    }

    private void copyHeader(final Response source,
                            final Response.ResponseBuilder target,
                            final String headerName) {
        final String value = source.getHeaderString(headerName);
        if (value != null) {
            target.header(headerName, value);
        }
    }

    private String extractFieldName(final Path propertyPath) {
        String fieldName = "form";

        for (Path.Node node : propertyPath) {
            final String nodeName = node.getName();
            if (nodeName == null || nodeName.isEmpty() || nodeName.startsWith("<")) {
                continue;
            }
            fieldName = "anyFieldPresent".equals(nodeName) ? "form" : nodeName;
        }

        return fieldName;
    }
}
