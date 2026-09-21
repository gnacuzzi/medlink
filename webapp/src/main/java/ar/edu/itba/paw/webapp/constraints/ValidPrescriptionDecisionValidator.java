package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.webapp.api.dto.UpdateRequestPrescriptionDto;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class ValidPrescriptionDecisionValidator
        implements ConstraintValidator<ValidPrescriptionDecision, UpdateRequestPrescriptionDto> {

    @Override
    public boolean isValid(final UpdateRequestPrescriptionDto request,
                           final ConstraintValidatorContext context) {
        if (request == null || (!request.isApproval() && !request.isRejection())) {
            return true;
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();
        if (request.isApproval()) {
            if (!hasText(request.getDescription())) {
                addViolation(context, "Description is required for approval", "description");
                valid = false;
            }
            if (!hasText(request.getFrequency())) {
                addViolation(context, "Frequency is required for approval", "frequency");
                valid = false;
            }
        } else if (!hasText(request.getDoctorNotes())) {
            addViolation(context, "Doctor notes are required for rejection", "doctorNotes");
            valid = false;
        }
        return valid;
    }

    private void addViolation(final ConstraintValidatorContext context,
                              final String message,
                              final String field) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }

    private boolean hasText(final String value) {
        return value != null && !value.trim().isEmpty();
    }
}
