package ar.edu.itba.paw.interfaces;

import java.util.Optional;

public interface PasswordResetConfirmationService {
    Optional<AuthenticationTokens> confirmResetAndSignIn(String token, String rawNewPassword);
}
