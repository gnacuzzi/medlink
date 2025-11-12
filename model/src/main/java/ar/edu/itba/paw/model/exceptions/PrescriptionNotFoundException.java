package ar.edu.itba.paw.model.exceptions;

public class PrescriptionNotFoundException extends GenericRuntimeException {

    public PrescriptionNotFoundException() {
        super(StatusCodes.NOT_FOUND, "Prescription not found");
    }

    public PrescriptionNotFoundException(String message) {
        super(StatusCodes.NOT_FOUND, message);
    }
}
