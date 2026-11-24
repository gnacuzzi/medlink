package ar.edu.itba.paw.interfaces;

import java.util.UUID;

public final class CancelAppointmentCommand {

    private final UUID appointmentId;
    public enum Transition {
        CANCELLED
    }

    private final Transition requestedTransition;

    public CancelAppointmentCommand(final UUID appointmentId, final Transition requestedTransition) {
        this.appointmentId = appointmentId;
        this.requestedTransition = requestedTransition;
    }

    public UUID getAppointmentId() { return appointmentId; }
    public Transition getRequestedTransition() { return requestedTransition; }
}
