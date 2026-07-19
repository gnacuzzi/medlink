package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateAppointmentDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.UUID;

@Component
public class CreateAppointmentHandler {

    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final MedicService medicService;
    private final Validator validator;

    public CreateAppointmentHandler(final AppointmentService appointmentService,
                                    final PatientService patientService,
                                    final MedicService medicService,
                                    final Validator validator) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.medicService = medicService;
        this.validator = validator;
    }

    public Appointment handle(final CreateAppointmentDto requestDto, final PawUserDetails principal) {
        validate(requestDto);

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


    private void validate(final CreateAppointmentDto requestDto) {
        final Map<String, String> fieldErrors = new LinkedHashMap<>();

        if (requestDto == null) {
            throw new ApiValidationException("Validation failed.", fieldErrors);
        }

        final Set<ConstraintViolation<CreateAppointmentDto>> violations = validator.validate(requestDto);
        for (ConstraintViolation<CreateAppointmentDto> violation : violations) {
            fieldErrors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }

        if (!fieldErrors.isEmpty()) {
            throw new ApiValidationException("Validation failed.", fieldErrors);
        }
    }

    public static class ForbiddenOperationException extends RuntimeException {
    }
}
