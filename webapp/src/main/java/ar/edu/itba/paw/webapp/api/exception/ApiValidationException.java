package ar.edu.itba.paw.webapp.api.exception;

import java.util.Collections;
import java.util.Map;

public class ApiValidationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public ApiValidationException(final String message, final Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors == null ? Collections.emptyMap() : fieldErrors;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}

