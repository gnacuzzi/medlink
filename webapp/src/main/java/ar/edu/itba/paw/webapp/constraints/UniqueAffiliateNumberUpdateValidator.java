package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.UUID;

@Component
public class UniqueAffiliateNumberUpdateValidator implements ConstraintValidator<UniqueAffiliateNumberUpdate, String> {

    @Autowired
    private PatientService patientService;

    @Override
    public void initialize(UniqueAffiliateNumberUpdate constraintAnnotation) {
    }

    @Override
    public boolean isValid(String affiliateNumber, ConstraintValidatorContext context) {
        if (affiliateNumber == null || affiliateNumber.trim().isEmpty()) {
            return true; // Let @NotBlank handle empty values
        }

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof ar.edu.itba.paw.webapp.auth.PawUserDetails) {
                ar.edu.itba.paw.webapp.auth.PawUserDetails pawUserDetails = (ar.edu.itba.paw.webapp.auth.PawUserDetails) auth
                        .getPrincipal();
                UUID currentPatientId = pawUserDetails.getRoleId();
                return !patientService.isAffiliateNumberInUse(affiliateNumber, currentPatientId);
            }
        } catch (Exception e) {
            // If we can't get the current patient, fall back to checking if affiliate
            // number exists at all
            return !patientService.isAffiliateNumberInUse(affiliateNumber, null);
        }

        // Fallback: check if affiliate number exists at all
        return !patientService.isAffiliateNumberInUse(affiliateNumber, null);
    }
}
