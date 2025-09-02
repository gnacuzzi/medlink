package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.MedicService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class UniqueLicenseNumberValidator implements ConstraintValidator<UniqueLicenseNumber, String> {

    @Autowired
    private MedicService medicServiceService;

    @Override
    public void initialize(UniqueLicenseNumber constraintAnnotation) {
    }

    @Override
    public boolean isValid(String licenseNumber, ConstraintValidatorContext context) {
        return medicServiceService.findAll(null, null, licenseNumber).isEmpty();
    }
}