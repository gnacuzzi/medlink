package ar.edu.itba.paw.model.exceptions;

public class RequestPrescriptionNotFoundException extends GenericRuntimeException {

    public RequestPrescriptionNotFoundException() {
        super(StatusCodes.NOT_FOUND, "RequestPrescription not found");
    }

    public RequestPrescriptionNotFoundException(String message) {
        super(StatusCodes.NOT_FOUND, message);
    }
}
