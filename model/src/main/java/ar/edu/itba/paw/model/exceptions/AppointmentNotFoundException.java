package ar.edu.itba.paw.model.exceptions;

public class AppointmentNotFoundException extends RuntimeException {
    public AppointmentNotFoundException(String message) {
        super(message);
    }
    
    public AppointmentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
