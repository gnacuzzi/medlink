package ar.edu.itba.paw.webapp.constraints;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = NoScheduleOverlapValidator.class)
public @interface NoScheduleOverlap {
    
    String message() default "{schedule.validation.overlap}";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
