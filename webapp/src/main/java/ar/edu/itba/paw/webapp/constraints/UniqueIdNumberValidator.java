package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

@Component
public class UniqueIdNumberValidator implements ConstraintValidator<UniqueIdNumber, String> {

    @Autowired
    private UserService userService;

    @Override
    public void initialize(UniqueIdNumber constraintAnnotation) {
    }

    @Override
    public boolean isValid(String idNumber, ConstraintValidatorContext context) {
        return !userService.isIdNumberInUse(idNumber, null);
    }
}
