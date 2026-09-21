package ar.edu.itba.paw.model.exceptions;

public class ScheduleNotFoundException extends GenericRuntimeException {
    public ScheduleNotFoundException(String message) {
        super(StatusCodes.NOT_FOUND, message);
    }
}
