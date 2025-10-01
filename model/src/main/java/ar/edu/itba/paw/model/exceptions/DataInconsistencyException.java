package ar.edu.itba.paw.model.exceptions;

public class DataInconsistencyException extends GenericRuntimeException {
    public DataInconsistencyException() {
        super(StatusCodes.CONFLICT, "Data inconsistency detected");
    }
    
    public DataInconsistencyException(String message) {
        super(StatusCodes.CONFLICT, message);
    }
}