package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateRequestPrescriptionDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CreatePrescriptionRequestHandler {

    private final RequestPrescriptionService requestPrescriptionService;
    private final PatientService patientService;
    private final PrescriptionService prescriptionService;

    public CreatePrescriptionRequestHandler(final RequestPrescriptionService requestPrescriptionService,
                                            final PatientService patientService,
                                            final PrescriptionService prescriptionService) {
        this.requestPrescriptionService = requestPrescriptionService;
        this.patientService = patientService;
        this.prescriptionService = prescriptionService;
    }

    public RequestPrescription handle(final CreateRequestPrescriptionDto requestDto, final PawUserDetails principal) {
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

    public static class ForbiddenOperationException extends RuntimeException {
    }
}
