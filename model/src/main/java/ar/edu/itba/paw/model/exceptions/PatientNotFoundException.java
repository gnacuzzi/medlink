package ar.edu.itba.paw.model.exceptions;

public class PatientNotFoundException extends GenericRuntimeException {
    
    public PatientNotFoundException() {
        super(StatusCodes.NOT_FOUND, "Patient not found");
    }
    
    public PatientNotFoundException(String message) {
        super(StatusCodes.NOT_FOUND, message);
    }
}
