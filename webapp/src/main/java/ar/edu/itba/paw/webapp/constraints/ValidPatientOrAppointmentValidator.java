package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.webapp.api.dto.PatientOrAppointmentRequest;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class ValidPatientOrAppointmentValidator
        implements ConstraintValidator<ValidPatientOrAppointment, PatientOrAppointmentRequest> {

    @Override
    public boolean isValid(final PatientOrAppointmentRequest request,
                           final ConstraintValidatorContext context) {
        if (request == null || hasText(request.getPatientId()) || hasText(request.getAppointmentId())) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("Patient or appointment is required")
                .addPropertyNode("patientId")
                .addConstraintViolation();
        return false;
    }

    private boolean hasText(final String value) {
        return value != null && !value.trim().isEmpty();
    }
}
