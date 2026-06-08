package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateMedicDto;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class CreateMedicHandler {

    private final MedicService medicService;

    public CreateMedicHandler(final MedicService medicService) {
        this.medicService = medicService;
    }

    public Medic handle(final CreateMedicDto requestDto) {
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
