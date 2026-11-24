package ar.edu.itba.paw.model.exceptions;

public class ForbiddenOperationException extends GenericRuntimeException {

    public ForbiddenOperationException() {
        super(StatusCodes.FORBIDDEN, "Forbidden operation");
    }

    public ForbiddenOperationException(final String message) {
        super(StatusCodes.FORBIDDEN, message);
    }
}
