package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.UUID;

@Component
public class UniqueMobileUpdateValidator implements ConstraintValidator<UniqueMobileUpdate, String> {

    private static final Logger LOGGER = LoggerFactory.getLogger(UniqueMobileUpdateValidator.class);

    @Autowired
    private UserService userService;

    @Override
    public void initialize(UniqueMobileUpdate constraintAnnotation) {
    }

    @Override
    public boolean isValid(String mobile, ConstraintValidatorContext context) {
        if (mobile == null || mobile.trim().isEmpty()) {
            return true; // Let @NotBlank handle empty values
        }

        LOGGER.debug("Validating mobile uniqueness for: {}", mobile);

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof ar.edu.itba.paw.webapp.auth.PawUserDetails) {
                ar.edu.itba.paw.webapp.auth.PawUserDetails pawUserDetails = 
                    (ar.edu.itba.paw.webapp.auth.PawUserDetails) auth.getPrincipal();
                LOGGER.debug("Current user: {}", pawUserDetails.getUsername());
                
                // Get the user ID from the username (email) since PawUserDetails doesn't have getUserId()
                UUID currentUserId = userService.findByEmail(pawUserDetails.getUsername())
                    .map(user -> user.getId()).orElse(null);
                
                if (currentUserId != null) {
                    LOGGER.debug("Current user ID: {}", currentUserId);
                    boolean isInUse = userService.isMobileInUse(mobile, currentUserId);
                    LOGGER.debug("Mobile {} is in use (excluding current user): {}", mobile, isInUse);
                    return !isInUse;
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Error getting current user context: {}", e.getMessage());
            // If we can't get the current user, fall back to checking if mobile exists at all
            return !userService.isMobileInUse(mobile, null);
        }

        // Fallback: check if mobile exists at all
        LOGGER.debug("Fallback: checking if mobile exists at all");
        return !userService.isMobileInUse(mobile, null);
    }
}
