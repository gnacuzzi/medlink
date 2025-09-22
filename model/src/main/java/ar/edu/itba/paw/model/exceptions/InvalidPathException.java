package ar.edu.itba.paw.model.exceptions;

public class InvalidPathException extends GenericRuntimeException {

    public InvalidPathException() {
        super(StatusCodes.BAD_REQUEST, "Invalid path provided");
    }

    public InvalidPathException(String message) {
        super(StatusCodes.BAD_REQUEST, message);
    }
}
