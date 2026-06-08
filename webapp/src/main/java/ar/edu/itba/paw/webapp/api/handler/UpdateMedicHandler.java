package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.ProfileService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.UpdateMedicDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.UUID;

@Component
public class UpdateMedicHandler {

    private final MedicService medicService;
    private final ProfileService profileService;

    public UpdateMedicHandler(final MedicService medicService,
                              final ProfileService profileService) {
        this.medicService = medicService;
        this.profileService = profileService;
    }

    public Medic handle(final String id, final UpdateMedicDto requestDto, final PawUserDetails principal) {
        if (principal == null || !principal.isMedic()) {
            throw new ForbiddenOperationException();
        }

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

        final String firstName = coalesceTrimmed(requestDto.getFirstName(), existing.getFirstName());
        final String lastName = coalesceTrimmed(requestDto.getLastName(), existing.getLastName());
        final String email = coalesceTrimmed(requestDto.getEmail(), existing.getEmail());
        final String mobile = coalesceTrimmed(requestDto.getMobile(), existing.getMobile());
        final String locale = coalesceTrimmed(requestDto.getLocale(), existing.getUser() != null ? existing.getUser().getLocale() : "es");
        final String specialty = coalesceTrimmed(requestDto.getSpecialty(), existing.getSpecialty());
        final String licenseNumber = coalesceTrimmed(requestDto.getLicenseNumber(), existing.getLicenseNumber());
        final String name = coalesceTrimmed(requestDto.getName(), existing.getName());
        final String address = coalesceTrimmed(requestDto.getAddress(), existing.getAddress());
        final String city = coalesceTrimmed(requestDto.getCity(), existing.getCity());
        final String postalCode = coalesceTrimmed(requestDto.getPostalCode(), existing.getPostalCode());
        final String country = coalesceTrimmed(requestDto.getCountry(), existing.getCountry());
        final LocalTime appointmentDuration = requestDto.getAppointmentDurationMinutes() == null
                ? existing.getAppointmentDuration()
                : parseDurationOrNull(requestDto.getAppointmentDurationMinutes());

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

    public static class ForbiddenOperationException extends RuntimeException {
    }

    public static class MedicNotFoundException extends RuntimeException {
    }
}
