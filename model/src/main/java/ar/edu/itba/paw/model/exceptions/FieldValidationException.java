package ar.edu.itba.paw.model.exceptions;

import java.util.Map;

public class FieldValidationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public FieldValidationException(final String message, final Map<String, String> fieldErrors, final Throwable cause) {
        super(message, cause);
        this.fieldErrors = Map.copyOf(fieldErrors);
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
