package ar.edu.itba.paw.model.exceptions;

public class InvalidTokenException extends GenericRuntimeException {
    public InvalidTokenException() {
        super(StatusCodes.BAD_REQUEST, "Invalid token");
    }
    
    public InvalidTokenException(String message) {
        super(StatusCodes.BAD_REQUEST ,message);
    }
}