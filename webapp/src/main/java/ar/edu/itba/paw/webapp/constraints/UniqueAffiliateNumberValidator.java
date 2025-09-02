package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.dto.PatientDto;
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
        return patientService.findByAffiliateNumber(affiliateNumber) == null;
    }
}