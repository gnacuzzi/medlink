package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreatePatientDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Component
public class CreatePatientHandler {

    private final PatientService patientService;
    private final Validator validator;

    public CreatePatientHandler(final PatientService patientService,
                                final Validator validator) {
        this.patientService = patientService;
        this.validator = validator;
    }

    public Patient handle(final CreatePatientDto requestDto) {
        validate(requestDto);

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

    private void validate(final CreatePatientDto requestDto) {
        final Set<ConstraintViolation<CreatePatientDto>> violations = validator.validate(requestDto);
        if (violations.isEmpty()) {
            return;
        }

        final Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (ConstraintViolation<CreatePatientDto> violation : violations) {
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
}
