package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.webapp.api.dto.TokenRequestDto;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class ValidTokenRequestValidator implements ConstraintValidator<ValidTokenRequest, TokenRequestDto> {

    @Override
    public boolean isValid(final TokenRequestDto request, final ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }

        final boolean hasRefreshToken = hasText(request.getRefreshToken());
        final boolean hasEmail = hasText(request.getEmail());
        final boolean hasPassword = hasText(request.getPassword());
        context.disableDefaultConstraintViolation();

        if (hasRefreshToken) {
            if (hasEmail || hasPassword) {
                addViolation(context, "{auth.request.ambiguous}", "form");
                return false;
            }
            return true;
        }

        boolean valid = true;
        if (!hasEmail) {
            addViolation(context, "{patientForm.email.required}", "email");
            valid = false;
        }
        if (!hasPassword) {
            addViolation(context, "{patientForm.password.required}", "password");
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
