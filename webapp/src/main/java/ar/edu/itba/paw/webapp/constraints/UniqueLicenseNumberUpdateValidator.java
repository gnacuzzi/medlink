package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.MedicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.UUID;

@Component
public class UniqueLicenseNumberUpdateValidator implements ConstraintValidator<UniqueLicenseNumberUpdate, String> {

    @Autowired
    private MedicService medicService;

    @Override
    public void initialize(UniqueLicenseNumberUpdate constraintAnnotation) {
    }

    @Override
    public boolean isValid(String licenseNumber, ConstraintValidatorContext context) {
        if (licenseNumber == null || licenseNumber.trim().isEmpty()) {
            return true; // Let @NotBlank handle empty values
        }

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof ar.edu.itba.paw.webapp.auth.PawUserDetails) {
                ar.edu.itba.paw.webapp.auth.PawUserDetails pawUserDetails = 
                    (ar.edu.itba.paw.webapp.auth.PawUserDetails) auth.getPrincipal();
                UUID currentMedicId = pawUserDetails.getRoleId();
                return !medicService.isLicenseNumberInUse(licenseNumber, currentMedicId);
            }
        } catch (Exception e) {
            // If we can't get the current medic, fall back to checking if license number exists at all
            return !medicService.isLicenseNumberInUse(licenseNumber, null);
        }

        // Fallback: check if license number exists at all
        return !medicService.isLicenseNumberInUse(licenseNumber, null);
    }
}
