package ar.edu.itba.paw.webapp.constraints;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;

public class PasswordsMatchValidator implements ConstraintValidator<PasswordsMatch, Object> {

    private String passwordField;
    private String confirmField;

    @Override
    public void initialize(PasswordsMatch constraintAnnotation) {
        this.passwordField = constraintAnnotation.passwordField();
        this.confirmField = constraintAnnotation.passwordConfirmField();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;

        try {
            Class<?> clazz = value.getClass();

            Field password = clazz.getDeclaredField(passwordField);
            Field confirm = clazz.getDeclaredField(confirmField);

            password.setAccessible(true);
            confirm.setAccessible(true);

            Object p1 = password.get(value);
            Object p2 = confirm.get(value);

            if (p1 == null || p2 == null) return true;

            boolean matches = p1.equals(p2);

            if (!matches) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                        .addPropertyNode(confirmField)
                        .addConstraintViolation();
            }

            return matches;

        } catch (NoSuchFieldException | IllegalAccessException e) {
            return false;
        }
    }
}
