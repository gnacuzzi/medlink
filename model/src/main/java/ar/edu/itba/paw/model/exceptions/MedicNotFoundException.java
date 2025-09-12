package ar.edu.itba.paw.model.exceptions;

public class MedicNotFoundException extends GenericRuntimeException {
    
    public MedicNotFoundException() {
        super(StatusCodes.NOT_FOUND, "Medic not found");
    }
    
    public MedicNotFoundException(String message) {
        super(StatusCodes.NOT_FOUND, message);
    }
}
