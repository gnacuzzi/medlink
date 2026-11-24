package ar.edu.itba.paw.model.exceptions;

import java.util.Collections;

public class ScheduleConflictException extends ConflictException {
    public ScheduleConflictException(String message) {
        super(Collections.singletonMap("weekdays", "scheduleOverlap"), message);
    }
}
