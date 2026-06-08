package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreatePatientDto;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CreatePatientHandler {

    private final PatientService patientService;

    public CreatePatientHandler(final PatientService patientService) {
        this.patientService = patientService;
    }

    public Patient handle(final CreatePatientDto requestDto) {
        final LocalDate dateOfBirth = parseDateOrNull(requestDto.getDateOfBirth());
        if (dateOfBirth == null) {
            throw new InvalidParameterException("Invalid date of birth");
        }

        final Patient created = patientService.createOrUpdatePatient(
                requestDto.getIdNumber().trim(),
                requestDto.getFirstName().trim(),
                requestDto.getLastName().trim(),
                dateOfBirth,
                requestDto.getEmail().trim(),
                requestDto.getMobile().trim(),
                requestDto.getCoverageName().trim(),
                requestDto.getCoveragePlan().trim(),
                requestDto.getAffiliateNumber().trim(),
                requestDto.getPassword(),
                "es"
        );

        return patientService.findById(created.getId())
                .orElseThrow(() -> new InvalidParameterException("Patient not found"));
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
}
