package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.ProfileService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.UpdateMedicDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class UpdateMedicHandler {

    private final MedicService medicService;
    private final ProfileService profileService;
    private final Validator validator;

    public UpdateMedicHandler(final MedicService medicService,
                              final ProfileService profileService,
                              final Validator validator) {
        this.medicService = medicService;
        this.profileService = profileService;
        this.validator = validator;
    }

    public Medic handle(final String id, final UpdateMedicDto requestDto, final PawUserDetails principal) {
        if (principal == null || !principal.isMedic()) {
            throw new ForbiddenOperationException();
        }

        final UpdateMedicDto safeRequestDto = requestDto == null ? new UpdateMedicDto() : requestDto;

        final UUID medicId = parseUuidOrNull(id);
        if (medicId == null) {
            throw new InvalidParameterException("Invalid medic id");
        }

        final Medic existing = medicService.findById(medicId)
                .orElseThrow(MedicNotFoundException::new);

        final Medic ownMedic = medicService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new InvalidParameterException("Medic not found"));
        if (!ownMedic.getId().equals(medicId)) {
            throw new ForbiddenOperationException();
        }

        final String firstName = coalesceTrimmed(safeRequestDto.getFirstName(), existing.getFirstName());
        final String lastName = coalesceTrimmed(safeRequestDto.getLastName(), existing.getLastName());
        final String email = coalesceTrimmed(safeRequestDto.getEmail(), existing.getEmail());
        final String mobile = coalesceTrimmed(safeRequestDto.getMobile(), existing.getMobile());
        final String locale = coalesceTrimmed(safeRequestDto.getLocale(), existing.getUser() != null ? existing.getUser().getLocale() : "es");
        final String specialty = coalesceTrimmed(safeRequestDto.getSpecialty(), existing.getSpecialty());
        final String licenseNumber = coalesceTrimmed(safeRequestDto.getLicenseNumber(), existing.getLicenseNumber());
        final String name = coalesceTrimmed(safeRequestDto.getName(), existing.getName());
        final String address = coalesceTrimmed(safeRequestDto.getAddress(), existing.getAddress());
        final String city = coalesceTrimmed(safeRequestDto.getCity(), existing.getCity());
        final String postalCode = coalesceTrimmed(safeRequestDto.getPostalCode(), existing.getPostalCode());
        final String country = coalesceTrimmed(safeRequestDto.getCountry(), existing.getCountry());
        final LocalTime appointmentDuration = safeRequestDto.getAppointmentDurationMinutes() == null
                ? existing.getAppointmentDuration()
                : parseDurationOrNull(safeRequestDto.getAppointmentDurationMinutes());

        validateMergedRequest(
                firstName,
                lastName,
                email,
                mobile,
                locale,
                specialty,
                licenseNumber,
                name,
                address,
                city,
                postalCode,
                country,
                safeRequestDto.getAppointmentDurationMinutes() == null
                        ? existing.getAppointmentDuration().getHour() * 60 + existing.getAppointmentDuration().getMinute()
                        : safeRequestDto.getAppointmentDurationMinutes()
        );

        if (appointmentDuration == null) {
            throw new InvalidParameterException("Invalid appointment duration");
        }

        profileService.updateMedicProfile(
                medicId,
                existing.getUser().getId(),
                firstName,
                lastName,
                existing.getDateOfBirth(),
                email,
                mobile,
                locale,
                licenseNumber,
                specialty,
                address,
                city,
                postalCode,
                country,
                appointmentDuration
        );
        medicService.updateOfficeData(medicId, name, address, city, postalCode, country, appointmentDuration);

        return medicService.findById(medicId)
                .orElseThrow(MedicNotFoundException::new);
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

    private LocalTime parseDurationOrNull(final Integer minutes) {
        if (minutes == null || minutes <= 0 || minutes >= 24 * 60) {
            return null;
        }
        return LocalTime.of(minutes / 60, minutes % 60);
    }

    private String coalesceTrimmed(final String candidate, final String fallback) {
        final String trimmed = trimToNull(candidate);
        return trimmed != null ? trimmed : fallback;
    }

    private String trimToNull(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void validateMergedRequest(final String firstName,
                                       final String lastName,
                                       final String email,
                                       final String mobile,
                                       final String locale,
                                       final String specialty,
                                       final String licenseNumber,
                                       final String name,
                                       final String address,
                                       final String city,
                                       final String postalCode,
                                       final String country,
                                       final Integer appointmentDurationMinutes) {
        final UpdateMedicDto mergedDto = new UpdateMedicDto();
        mergedDto.setFirstName(firstName);
        mergedDto.setLastName(lastName);
        mergedDto.setEmail(email);
        mergedDto.setMobile(mobile);
        mergedDto.setLocale(locale);
        mergedDto.setSpecialty(specialty);
        mergedDto.setLicenseNumber(licenseNumber);
        mergedDto.setName(name);
        mergedDto.setAddress(address);
        mergedDto.setCity(city);
        mergedDto.setPostalCode(postalCode);
        mergedDto.setCountry(country);
        mergedDto.setAppointmentDurationMinutes(appointmentDurationMinutes);

        final Set<ConstraintViolation<UpdateMedicDto>> violations = validator.validate(mergedDto);
        if (violations.isEmpty()) {
            return;
        }

        final Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (ConstraintViolation<UpdateMedicDto> violation : violations) {
            fieldErrors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }

        throw new ApiValidationException("Validation failed.", fieldErrors);
    }

    public static class ForbiddenOperationException extends RuntimeException {
    }

    public static class MedicNotFoundException extends RuntimeException {
    }
}
