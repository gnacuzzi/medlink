package ar.edu.itba.paw.model.exceptions;

public class InvalidStateException extends GenericRuntimeException {

    public InvalidStateException() {
        super(StatusCodes.BAD_REQUEST, "Invalid state reached");
    }

    public InvalidStateException(String message) {
        super(StatusCodes.CONFLICT, message);
    }
}
