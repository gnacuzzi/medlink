package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.UserService;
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
    private final UserService userService;
    private final Validator validator;

    public CreateMedicHandler(final MedicService medicService,
                              final UserService userService,
                              final Validator validator) {
        this.medicService = medicService;
        this.userService = userService;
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
        final Map<String, String> fieldErrors = new LinkedHashMap<>();

        final Set<ConstraintViolation<CreateMedicDto>> violations = validator.validate(requestDto);
        for (ConstraintViolation<CreateMedicDto> violation : violations) {
            fieldErrors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }

        final String idNumber = trimToNull(requestDto.getIdNumber());
        if (idNumber != null && userService.isIdNumberInUse(idNumber, null)) {
            fieldErrors.putIfAbsent("idNumber", "ID number already exists");
        }

        final String email = trimToNull(requestDto.getEmail());
        if (email != null && userService.isEmailInUse(email, null)) {
            fieldErrors.putIfAbsent("email", "This email is already in use by another user");
        }

        final String mobile = trimToNull(requestDto.getMobile());
        if (mobile != null && userService.isMobileInUse(mobile, null)) {
            fieldErrors.putIfAbsent("mobile", "This phone number is already in use by another user");
        }

        final String licenseNumber = trimToNull(requestDto.getLicenseNumber());
        if (licenseNumber != null && medicService.isLicenseNumberInUse(licenseNumber, null)) {
            fieldErrors.putIfAbsent("licenseNumber", "This license number is already in use by another medic");
        }

        if (fieldErrors.isEmpty()) {
            return;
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
