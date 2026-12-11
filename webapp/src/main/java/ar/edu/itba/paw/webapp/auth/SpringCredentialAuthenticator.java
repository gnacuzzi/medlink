package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.AuthenticationPrincipal;
import ar.edu.itba.paw.interfaces.CredentialAuthenticator;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class SpringCredentialAuthenticator implements CredentialAuthenticator {

    private final AuthenticationManager authenticationManager;

    public SpringCredentialAuthenticator(final AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    public Optional<AuthenticationPrincipal> authenticate(final String email, final String password) {
        try {
            final Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password));
            if (!(authentication.getPrincipal() instanceof PawUserDetails)) {
                return Optional.empty();
            }
            return Optional.of(toPrincipal((PawUserDetails) authentication.getPrincipal()));
        } catch (BadCredentialsException e) {
            return Optional.empty();
        }
    }

    private AuthenticationPrincipal toPrincipal(final PawUserDetails principal) {
        return new AuthenticationPrincipal(
                principal.getUserId(),
                principal.getRoleId(),
                principal.getUsername(),
                principal.getCredentialVersion(),
                principal.getAuthorities().stream()
                        .map(authority -> authority.getAuthority())
                        .collect(Collectors.toList())
        );
    }
}
