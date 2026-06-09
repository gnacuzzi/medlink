package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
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
    private final UserService userService;
    private final Validator validator;

    public CreatePatientHandler(final PatientService patientService,
                                final UserService userService,
                                final Validator validator) {
        this.patientService = patientService;
        this.userService = userService;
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
        final Map<String, String> fieldErrors = new LinkedHashMap<>();

        final Set<ConstraintViolation<CreatePatientDto>> violations = validator.validate(requestDto);
        for (ConstraintViolation<CreatePatientDto> violation : violations) {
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

        final String affiliateNumber = trimToNull(requestDto.getAffiliateNumber());
        if (affiliateNumber != null && patientService.isAffiliateNumberInUse(affiliateNumber, null)) {
            fieldErrors.putIfAbsent("affiliateNumber", "This affiliate number is already in use by another patient");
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

    private String trimToNull(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
