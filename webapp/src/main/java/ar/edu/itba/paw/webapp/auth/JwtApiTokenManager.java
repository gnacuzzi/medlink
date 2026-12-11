package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.ApiTokenManager;
import ar.edu.itba.paw.interfaces.AuthenticationPrincipal;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class JwtApiTokenManager implements ApiTokenManager {

    private final ApiTokenService apiTokenService;

    public JwtApiTokenManager(final ApiTokenService apiTokenService) {
        this.apiTokenService = apiTokenService;
    }

    @Override
    public Optional<AuthenticationPrincipal> parseRefreshToken(final String refreshToken) {
        final PawUserDetails principal = apiTokenService.parseRefreshToken(refreshToken);
        if (principal == null) {
            return Optional.empty();
        }
        return Optional.of(new AuthenticationPrincipal(
                principal.getUserId(),
                principal.getRoleId(),
                principal.getUsername(),
                principal.getCredentialVersion(),
                principal.getAuthorities().stream()
                        .map(authority -> authority.getAuthority())
                        .collect(Collectors.toList())
        ));
    }

    @Override
    public AuthenticationTokens issue(final AuthenticationPrincipal principal) {
        final PawUserDetails userDetails = new PawUserDetails(
                principal.getResourceId(),
                principal.getUsername(),
                "",
                principal.getAuthorities().stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList()),
                principal.getUserId(),
                principal.getCredentialVersion()
        );
        return new AuthenticationTokens(
                apiTokenService.issueAccessToken(userDetails),
                apiTokenService.issueRefreshToken(userDetails),
                "Bearer",
                apiTokenService.getExpirationSeconds()
        );
    }
}
