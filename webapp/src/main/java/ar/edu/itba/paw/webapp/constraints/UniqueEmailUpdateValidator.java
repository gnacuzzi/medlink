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
public class UniqueEmailUpdateValidator implements ConstraintValidator<UniqueEmailUpdate, String> {

    private static final Logger LOGGER = LoggerFactory.getLogger(UniqueEmailUpdateValidator.class);

    @Autowired
    private UserService userService;

    @Override
    public void initialize(UniqueEmailUpdate constraintAnnotation) {
    }

    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        if (email == null || email.trim().isEmpty()) {
            return true; // Let @NotBlank handle empty values
        }

        LOGGER.debug("Validating email uniqueness for: {}", email);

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
                    boolean isInUse = userService.isEmailInUse(email, currentUserId);
                    LOGGER.debug("Email {} is in use (excluding current user): {}", email, isInUse);
                    return !isInUse;
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Error getting current user context: {}", e.getMessage());
            // If we can't get the current user, fall back to checking if email exists at all
            return !userService.isEmailInUse(email, null);
        }

        // Fallback: check if email exists at all
        LOGGER.debug("Fallback: checking if email exists at all");
        return !userService.isEmailInUse(email, null);
    }
}
