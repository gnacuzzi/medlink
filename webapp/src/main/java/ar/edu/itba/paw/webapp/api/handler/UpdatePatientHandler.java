package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.ProfileService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.UpdatePatientDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class UpdatePatientHandler {

    private final PatientService patientService;
    private final ProfileService profileService;
    private final Validator validator;

    public UpdatePatientHandler(final PatientService patientService,
                                final ProfileService profileService,
                                final Validator validator) {
        this.patientService = patientService;
        this.profileService = profileService;
        this.validator = validator;
    }

    public Patient handle(final String id, final UpdatePatientDto requestDto, final PawUserDetails principal) {
        if (principal == null || !principal.isPatient()) {
            throw new ForbiddenOperationException();
        }

        final UpdatePatientDto safeRequestDto = requestDto == null ? new UpdatePatientDto() : requestDto;

        final UUID patientId = parseUuidOrNull(id);
        if (patientId == null) {
            throw new InvalidParameterException("Invalid patient id");
        }

        final Patient existing = patientService.findById(patientId)
                .orElseThrow(PatientNotFoundException::new);

        final Patient ownPatient = patientService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new InvalidParameterException("Patient not found"));
        if (!ownPatient.getId().equals(patientId)) {
            throw new ForbiddenOperationException();
        }

        final String firstName = coalesceTrimmed(safeRequestDto.getFirstName(), existing.getFirstName());
        final String lastName = coalesceTrimmed(safeRequestDto.getLastName(), existing.getLastName());
        final String email = coalesceTrimmed(safeRequestDto.getEmail(), existing.getEmail());
        final String mobile = coalesceTrimmed(safeRequestDto.getMobile(), existing.getMobile());
        final String locale = coalesceTrimmed(safeRequestDto.getLocale(), existing.getUser() != null ? existing.getUser().getLocale() : "es");
        final String coverageName = coalesceTrimmed(safeRequestDto.getCoverageName(), existing.getCoverageName());
        final String coveragePlan = coalesceTrimmed(safeRequestDto.getCoveragePlan(), existing.getCoveragePlan());
        final String affiliateNumber = coalesceTrimmed(safeRequestDto.getAffiliateNumber(), existing.getAffiliateNumber());

        validateMergedRequest(
                firstName,
                lastName,
                email,
                mobile,
                locale,
                coverageName,
                coveragePlan,
                affiliateNumber
        );

        profileService.updatePatientProfile(
                patientId,
                existing.getUser().getId(),
                firstName,
                lastName,
                existing.getDateOfBirth(),
                email,
                mobile,
                locale,
                coverageName,
                coveragePlan,
                affiliateNumber
        );

        return patientService.findById(patientId)
                .orElseThrow(PatientNotFoundException::new);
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
                                       final String coverageName,
                                       final String coveragePlan,
                                       final String affiliateNumber) {
        final UpdatePatientDto mergedDto = new UpdatePatientDto();
        mergedDto.setFirstName(firstName);
        mergedDto.setLastName(lastName);
        mergedDto.setEmail(email);
        mergedDto.setMobile(mobile);
        mergedDto.setLocale(locale);
        mergedDto.setCoverageName(coverageName);
        mergedDto.setCoveragePlan(coveragePlan);
        mergedDto.setAffiliateNumber(affiliateNumber);

        final Set<ConstraintViolation<UpdatePatientDto>> violations = validator.validate(mergedDto);
        if (violations.isEmpty()) {
            return;
        }

        final Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (ConstraintViolation<UpdatePatientDto> violation : violations) {
            fieldErrors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }

        throw new ApiValidationException("Validation failed.", fieldErrors);
    }

    public static class ForbiddenOperationException extends RuntimeException {
    }

    public static class PatientNotFoundException extends RuntimeException {
    }
}
