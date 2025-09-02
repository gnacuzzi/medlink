package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class UniqueMobileValidator implements ConstraintValidator<UniqueMobile, String> {

    @Autowired
    private UserService userService;

    @Override
    public void initialize(UniqueMobile constraintAnnotation) {
    }

    @Override
    public boolean isValid(String mobile, ConstraintValidatorContext context) {
        return userService.findByMobile(mobile) == null;
    }
}