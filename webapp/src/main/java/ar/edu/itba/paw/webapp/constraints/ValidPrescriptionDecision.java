package ar.edu.itba.paw.webapp.constraints;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidPrescriptionDecisionValidator.class)
public @interface ValidPrescriptionDecision {
    String message() default "Invalid prescription decision";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
