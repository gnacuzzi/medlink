package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class UniqueIdNumberValidator implements ConstraintValidator<UniqueIdNumber, String> {

    @Autowired
    private UserService userService;

    @Override
    public void initialize(UniqueIdNumber constraintAnnotation) {
    }

    @Override
    public boolean isValid(String idNumber, ConstraintValidatorContext context) {
        return userService.findByIdNumber(idNumber) == null;
    }
}