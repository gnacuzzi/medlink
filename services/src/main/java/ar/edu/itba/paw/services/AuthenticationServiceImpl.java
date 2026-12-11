package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ApiTokenManager;
import ar.edu.itba.paw.interfaces.AuthenticationPrincipal;
import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.interfaces.CredentialAuthenticator;
import ar.edu.itba.paw.model.exceptions.InvalidCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private final CredentialAuthenticator credentialAuthenticator;
    private final ApiTokenManager tokenManager;

    public AuthenticationServiceImpl(final CredentialAuthenticator credentialAuthenticator,
                                     final ApiTokenManager tokenManager) {
        this.credentialAuthenticator = credentialAuthenticator;
        this.tokenManager = tokenManager;
    }

    @Override
    public AuthenticationTokens authenticate(final String email, final String password) {
        final AuthenticationPrincipal principal = credentialAuthenticator.authenticate(email, password)
                .orElseThrow(InvalidCredentialsException::new);
        return tokenManager.issue(principal);
    }

    @Override
    public AuthenticationTokens refresh(final String refreshToken) {
        final AuthenticationPrincipal principal = tokenManager.parseRefreshToken(refreshToken)
                .orElseThrow(InvalidCredentialsException::new);
        return tokenManager.issue(principal);
    }
}
