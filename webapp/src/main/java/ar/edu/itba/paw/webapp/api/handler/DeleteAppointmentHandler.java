package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class DeleteAppointmentHandler {

    private final AppointmentService appointmentService;

    public DeleteAppointmentHandler(final AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    public void handle(final String id, final PawUserDetails principal) {
        final UUID appointmentId = parseUuidOrNull(id);
        if (appointmentId == null) {
            throw new InvalidParameterException("Invalid appointment id");
        }

        final Optional<Appointment> appointmentOpt = appointmentService.findById(appointmentId);
        if (!appointmentOpt.isPresent()) {
            throw new AppointmentNotFoundException();
        }

        final boolean canCancel;
        if (principal != null && principal.isPatient()) {
            canCancel = appointmentService.canCancelByPatientUsername(appointmentId, principal.getUsername());
        } else if (principal != null && principal.isMedic()) {
            canCancel = appointmentService.canCancelByMedicUsername(appointmentId, principal.getUsername());
        } else {
            canCancel = false;
        }

        if (!canCancel) {
            throw new ForbiddenOperationException();
        }

        appointmentService.delete(appointmentId);
    }

    private UUID parseUuidOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static class ForbiddenOperationException extends RuntimeException {
    }

    public static class AppointmentNotFoundException extends RuntimeException {
    }
}
