package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.interfaces.PasswordResetConfirmationService;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PasswordResetConfirmationServiceImpl implements PasswordResetConfirmationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetConfirmationServiceImpl.class);

    private final PasswordResetService passwordResetService;
    private final AuthenticationService authenticationService;

    public PasswordResetConfirmationServiceImpl(final PasswordResetService passwordResetService,
                                                final AuthenticationService authenticationService) {
        this.passwordResetService = passwordResetService;
        this.authenticationService = authenticationService;
    }

    @Override
    public Optional<AuthenticationTokens> confirmResetAndSignIn(final String token, final String rawNewPassword) {
        // The reset transaction commits before authentication reads the new password.
        final String email = passwordResetService.confirmReset(token, rawNewPassword);
        try {
            return Optional.of(authenticationService.authenticate(email, rawNewPassword));
        } catch (RuntimeException exception) {
            LOGGER.warn("Password reset completed but automatic authentication failed for {}", email, exception);
            return Optional.empty();
        }
    }
}
