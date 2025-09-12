package ar.edu.itba.paw.model.exceptions;

public class InvalidParameterException extends GenericRuntimeException {
    
    public InvalidParameterException() {
        super(StatusCodes.BAD_REQUEST, "Invalid parameter provided");
    }
    
    public InvalidParameterException(String message) {
        super(StatusCodes.BAD_REQUEST, message);
    }
}
