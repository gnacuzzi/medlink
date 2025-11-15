package ar.edu.itba.paw.webapp.constraints;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = NotEmptyFilesValidator.class)
public @interface NotEmptyFiles {
    
    String message() default "{validation.files.notEmpty}";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
