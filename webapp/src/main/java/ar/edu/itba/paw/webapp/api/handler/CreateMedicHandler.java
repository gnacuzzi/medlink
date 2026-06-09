package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateMedicDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Component
public class CreateMedicHandler {

    private final MedicService medicService;
    private final Validator validator;

    public CreateMedicHandler(final MedicService medicService,
                              final Validator validator) {
        this.medicService = medicService;
        this.validator = validator;
    }

    public Medic handle(final CreateMedicDto requestDto) {
        validate(requestDto);

        final LocalDate dateOfBirth = parseDateOrNull(requestDto.getDateOfBirth());
        if (dateOfBirth == null) {
            throw new InvalidParameterException("Invalid date of birth");
        }

        final Medic created = medicService.createOrUpdateMedic(
                requestDto.getIdNumber().trim(),
                requestDto.getFirstName().trim(),
                requestDto.getLastName().trim(),
                dateOfBirth,
                requestDto.getEmail().trim(),
                requestDto.getMobile().trim(),
                requestDto.getLicenseNumber().trim(),
                requestDto.getSpecialty().trim(),
                requestDto.getPassword(),
                "es",
                trimToNull(requestDto.getName()) != null ? requestDto.getName().trim() : requestDto.getFirstName().trim(),
                requestDto.getAddress().trim(),
                requestDto.getCity().trim(),
                requestDto.getPostalCode().trim(),
                requestDto.getCountry().trim()
        );

        if (requestDto.getAppointmentDurationMinutes() != null) {
            final LocalTime appointmentDuration = parseDurationOrNull(requestDto.getAppointmentDurationMinutes());
            if (appointmentDuration == null) {
                throw new InvalidParameterException("Invalid appointment duration");
            }

            medicService.updateOfficeData(
                    created.getId(),
                    created.getName(),
                    created.getAddress(),
                    created.getCity(),
                    created.getPostalCode(),
                    created.getCountry(),
                    appointmentDuration
            );
        }

        return medicService.findById(created.getId())
                .orElseThrow(() -> new InvalidParameterException("Medic not found"));
    }

    private void validate(final CreateMedicDto requestDto) {
        final Set<ConstraintViolation<CreateMedicDto>> violations = validator.validate(requestDto);
        if (violations.isEmpty()) {
            return;
        }

        final Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (ConstraintViolation<CreateMedicDto> violation : violations) {
            fieldErrors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }

        throw new ApiValidationException("Validation failed.", fieldErrors);
    }

    private LocalDate parseDateOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private LocalTime parseDurationOrNull(final Integer minutes) {
        if (minutes == null || minutes <= 0 || minutes >= 24 * 60) {
            return null;
        }
        return LocalTime.of(minutes / 60, minutes % 60);
    }

    private String trimToNull(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
