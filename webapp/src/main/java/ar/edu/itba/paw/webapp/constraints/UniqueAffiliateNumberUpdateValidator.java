package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.UUID;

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
                ar.edu.itba.paw.webapp.auth.PawUserDetails pawUserDetails = 
                    (ar.edu.itba.paw.webapp.auth.PawUserDetails) auth.getPrincipal();
                UUID currentPatientId = pawUserDetails.getRoleId();
                
                // PatientService doesn't have isAffiliateNumberInUse, so we need to check manually
                var patients = patientService.findAll(affiliateNumber, null, null, null);
                return patients.stream().noneMatch(patient -> 
                    patient.getAffiliateNumber().equals(affiliateNumber) && 
                    !patient.getId().equals(currentPatientId));
            }
        } catch (Exception e) {
            // If we can't get the current patient, fall back to checking if affiliate number exists at all
            return patientService.findAll(affiliateNumber, null, null, null).isEmpty();
        }

        // Fallback: check if affiliate number exists at all
        return patientService.findAll(affiliateNumber, null, null, null).isEmpty();
    }
}
