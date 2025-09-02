package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class UniqueEmailValidator implements ConstraintValidator<UniqueEmail, String> {

    @Autowired
    private UserService userService;

    @Override
    public void initialize(UniqueEmail constraintAnnotation) {
    }

    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        return userService.findByEmail(email) == null;
    }
}
