package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.PatientService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class UniqueAffiliateNumberValidator implements ConstraintValidator<UniqueAffiliateNumber, String> {

    @Autowired
    private PatientService patientService;

    @Override
    public void initialize(UniqueAffiliateNumber constraintAnnotation) {
    }

    @Override
    public boolean isValid(String affiliateNumber, ConstraintValidatorContext context) {
        return patientService.findAll(affiliateNumber, null, null, null).isEmpty();
    }
}