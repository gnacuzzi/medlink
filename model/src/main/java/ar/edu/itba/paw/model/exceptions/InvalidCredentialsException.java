package ar.edu.itba.paw.model.exceptions;

public class InvalidCredentialsException extends GenericRuntimeException {
    public InvalidCredentialsException() {
        super(StatusCodes.UNAUTHORIZED, "Invalid credentials");
    }
}
