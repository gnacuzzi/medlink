package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.ProfileService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.UpdatePatientDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UpdatePatientHandler {

    private final PatientService patientService;
    private final ProfileService profileService;

    public UpdatePatientHandler(final PatientService patientService,
                                final ProfileService profileService) {
        this.patientService = patientService;
        this.profileService = profileService;
    }

    public Patient handle(final String id, final UpdatePatientDto requestDto, final PawUserDetails principal) {
        if (principal == null || !principal.isPatient()) {
            throw new ForbiddenOperationException();
        }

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

        final String firstName = coalesceTrimmed(requestDto.getFirstName(), existing.getFirstName());
        final String lastName = coalesceTrimmed(requestDto.getLastName(), existing.getLastName());
        final String email = coalesceTrimmed(requestDto.getEmail(), existing.getEmail());
        final String mobile = coalesceTrimmed(requestDto.getMobile(), existing.getMobile());
        final String locale = coalesceTrimmed(requestDto.getLocale(), existing.getUser() != null ? existing.getUser().getLocale() : "es");
        final String coverageName = coalesceTrimmed(requestDto.getCoverageName(), existing.getCoverageName());
        final String coveragePlan = coalesceTrimmed(requestDto.getCoveragePlan(), existing.getCoveragePlan());
        final String affiliateNumber = coalesceTrimmed(requestDto.getAffiliateNumber(), existing.getAffiliateNumber());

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

    public static class ForbiddenOperationException extends RuntimeException {
    }

    public static class PatientNotFoundException extends RuntimeException {
    }
}
