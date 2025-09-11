package ar.edu.itba.paw.model.exceptions;

public class DuplicateEntityException extends GenericRuntimeException {
    
    public DuplicateEntityException() {
        super(StatusCodes.CONFLICT, "Entity already exists");
    }
    
    public DuplicateEntityException(String message) {
        super(StatusCodes.CONFLICT, message);
    }
}
