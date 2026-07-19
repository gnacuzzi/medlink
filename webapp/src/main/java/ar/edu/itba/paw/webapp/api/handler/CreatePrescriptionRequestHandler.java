package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateRequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;

import java.util.UUID;
import java.util.Set;
import java.util.Map;
import java.util.LinkedHashMap;

@Component
public class CreatePrescriptionRequestHandler {

    private final RequestPrescriptionService requestPrescriptionService;
    private final PatientService patientService;
    private final PrescriptionService prescriptionService;
    private final Validator validator;

    public CreatePrescriptionRequestHandler(final RequestPrescriptionService requestPrescriptionService,
                                            final PatientService patientService,
                                            final PrescriptionService prescriptionService,
                                    final Validator validator) {
        this.requestPrescriptionService = requestPrescriptionService;
        this.patientService = patientService;
        this.prescriptionService = prescriptionService;
        this.validator = validator;
    }

    public RequestPrescription handle(final CreateRequestPrescriptionDto requestDto, final PawUserDetails principal) {
        validate(requestDto);

        if (principal == null || !principal.isPatient()) {
            throw new ForbiddenOperationException();
        }

        final UUID oldPrescriptionId = parseUuidOrNull(requestDto.getOldPrescriptionId());
        if (oldPrescriptionId == null) {
            throw new InvalidParameterException("Invalid prescription id");
        }

        if (!prescriptionService.isOwnedByPatientUsername(oldPrescriptionId, principal.getUsername())) {
            throw new ForbiddenOperationException();
        }

        final Patient patient = patientService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new InvalidParameterException("Patient not found"));

        return requestPrescriptionService.requestRefill(
                oldPrescriptionId,
                patient.getId(),
                requestDto.getPatientReason().trim()
        );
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


    private void validate(final CreateRequestPrescriptionDto requestDto) {
        final Map<String, String> fieldErrors = new LinkedHashMap<>();

        if (requestDto == null) {
            throw new ApiValidationException("Validation failed.", fieldErrors);
        }

        final Set<ConstraintViolation<CreateRequestPrescriptionDto>> violations = validator.validate(requestDto);
        for (ConstraintViolation<CreateRequestPrescriptionDto> violation : violations) {
            fieldErrors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }

        if (!fieldErrors.isEmpty()) {
            throw new ApiValidationException("Validation failed.", fieldErrors);
        }
    }

    public static class ForbiddenOperationException extends RuntimeException {
    }
}
