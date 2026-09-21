package ar.edu.itba.paw.interfaces;

import java.util.Optional;

public interface ApiTokenManager {
    Optional<AuthenticationPrincipal> parseRefreshToken(String refreshToken);
    AuthenticationTokens issue(AuthenticationPrincipal principal);
}
