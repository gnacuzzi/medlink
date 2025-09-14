package ar.edu.itba.paw.model.exceptions;

public class InvalidAppointmentTimeException extends RuntimeException {
    public InvalidAppointmentTimeException(String message) {
        super(message);
    }
    
    public InvalidAppointmentTimeException(String message, Throwable cause) {
        super(message, cause);
    }
}
