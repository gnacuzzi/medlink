package ar.edu.itba.paw.model.exceptions;

public class ScheduleConflictException extends RuntimeException {
    public ScheduleConflictException(String message) {
        super(message);
    }
    
    public ScheduleConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
