package ar.edu.itba.paw.model.exceptions;

public class ConflictException extends GenericRuntimeException {

    public ConflictException() {
        super(StatusCodes.CONFLICT, "Conflict");
    }

    public ConflictException(String message) {
        super(StatusCodes.CONFLICT, message);
    }
}
