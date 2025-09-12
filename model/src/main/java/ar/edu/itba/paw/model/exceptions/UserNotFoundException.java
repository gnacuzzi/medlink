package ar.edu.itba.paw.model.exceptions;

public class UserNotFoundException extends GenericRuntimeException {
    
    public UserNotFoundException() {
        super(StatusCodes.NOT_FOUND, "User not found");
    }
    
    public UserNotFoundException(String message) {
        super(StatusCodes.NOT_FOUND, message);
    }
}
