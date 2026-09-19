package ar.edu.itba.paw.model.exceptions;

public class AppointmentNotFoundException extends GenericRuntimeException {
    public AppointmentNotFoundException() {
        super(StatusCodes.NOT_FOUND, "Appointment not found");
    }

    public AppointmentNotFoundException(String message) {
        super(StatusCodes.NOT_FOUND, message);
    }
}
