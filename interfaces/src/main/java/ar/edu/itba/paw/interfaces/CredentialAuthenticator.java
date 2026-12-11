package ar.edu.itba.paw.interfaces;

import java.util.Optional;

public interface CredentialAuthenticator {
    Optional<AuthenticationPrincipal> authenticate(String email, String password);
}
