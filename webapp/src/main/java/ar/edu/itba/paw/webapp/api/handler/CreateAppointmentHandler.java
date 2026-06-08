package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateAppointmentDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class CreateAppointmentHandler {

    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final MedicService medicService;

    public CreateAppointmentHandler(final AppointmentService appointmentService,
                                    final PatientService patientService,
                                    final MedicService medicService) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.medicService = medicService;
    }

    public Appointment handle(final CreateAppointmentDto requestDto, final PawUserDetails principal) {
        final UUID medicId = parseUuidOrNull(requestDto.getMedicId());
        final UUID patientId = parseUuidOrNull(requestDto.getPatientId());
        final LocalDateTime appointmentAt = parseDateTimeOrNull(requestDto.getAppointmentAt());

        if (medicId == null || patientId == null || appointmentAt == null) {
            throw new InvalidParameterException("Invalid appointment payload");
        }

        if (principal != null && principal.isPatient()) {
            final Patient patient = patientService.findByEmail(principal.getUsername())
                    .orElseThrow(() -> new InvalidParameterException("Patient not found"));
            if (!patient.getId().equals(patientId)) {
                throw new ForbiddenOperationException();
            }
        } else if (principal != null && principal.isMedic()) {
            final Medic medic = medicService.findByEmail(principal.getUsername())
                    .orElseThrow(() -> new InvalidParameterException("Medic not found"));
            if (!medic.getId().equals(medicId)) {
                throw new ForbiddenOperationException();
            }
        } else {
            throw new ForbiddenOperationException();
        }

        return appointmentService.create(
                medicId,
                patientId,
                appointmentAt,
                requestDto.getReason().trim()
        );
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

    private LocalDateTime parseDateTimeOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value);
        } catch (Exception e) {
            return null;
        }
    }

    public static class ForbiddenOperationException extends RuntimeException {
    }
}
