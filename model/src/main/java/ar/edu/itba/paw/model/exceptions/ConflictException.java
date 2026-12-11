package ar.edu.itba.paw.model.exceptions;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ConflictException extends GenericRuntimeException {

    private final Map<String, String> fieldErrors;

    public ConflictException() {
        super(StatusCodes.CONFLICT, "Conflict");
        this.fieldErrors = Collections.emptyMap();
    }

    public ConflictException(String message) {
        super(StatusCodes.CONFLICT, message);
        this.fieldErrors = Collections.emptyMap();
    }

    public ConflictException(String field, String message) {
        super(StatusCodes.CONFLICT, message);
        this.fieldErrors = Collections.singletonMap(field, "alreadyExists");
    }

    public String getField() {
        return fieldErrors.isEmpty() ? null : fieldErrors.keySet().iterator().next();
    }

    public ConflictException(Map<String, String> fieldErrors, String message) {
        super(StatusCodes.CONFLICT, message);
        this.fieldErrors = fieldErrors == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
