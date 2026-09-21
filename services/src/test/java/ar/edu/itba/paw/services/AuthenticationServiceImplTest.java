package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ApiTokenManager;
import ar.edu.itba.paw.interfaces.AuthenticationPrincipal;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.interfaces.CredentialAuthenticator;
import ar.edu.itba.paw.model.exceptions.InvalidCredentialsException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AuthenticationServiceImplTest {

    private static final String EMAIL = "medic@example.com";
    private static final String PASSWORD = "secret";
    private static final String REFRESH_TOKEN = "refresh-token";

    @Mock
    private CredentialAuthenticator credentialAuthenticator;
    @Mock
    private ApiTokenManager tokenManager;
    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    @Test
    public void authenticateIssuesTokenPairForValidCredentials() {
        // 1. Precondiciones
        final AuthenticationPrincipal principal = principal();
        final AuthenticationTokens expected = tokens();
        when(credentialAuthenticator.authenticate(EMAIL, PASSWORD)).thenReturn(Optional.of(principal));
        when(tokenManager.issue(principal)).thenReturn(expected);

        // 2. Una única invocación al caso de uso
        final AuthenticationTokens result = authenticationService.authenticate(EMAIL, PASSWORD);

        // 3. Postcondiciones
        assertEquals(expected, result);
        verify(tokenManager).issue(principal);
    }

    @Test
    public void authenticateRejectsInvalidCredentials() {
        // 1. Precondiciones
        when(credentialAuthenticator.authenticate(EMAIL, PASSWORD)).thenReturn(Optional.empty());

        // 2. Una única invocación al caso de uso
        final InvalidCredentialsException exception = assertThrows(InvalidCredentialsException.class,
                () -> authenticationService.authenticate(EMAIL, PASSWORD));

        // 3. Postcondiciones
        assertEquals(401, exception.getStatusCode());
    }

    @Test
    public void refreshRotatesValidRefreshToken() {
        // 1. Precondiciones
        final AuthenticationPrincipal principal = principal();
        final AuthenticationTokens expected = tokens();
        when(tokenManager.parseRefreshToken(REFRESH_TOKEN)).thenReturn(Optional.of(principal));
        when(tokenManager.issue(principal)).thenReturn(expected);

        // 2. Una única invocación al caso de uso
        final AuthenticationTokens result = authenticationService.refresh(REFRESH_TOKEN);

        // 3. Postcondiciones
        assertEquals(expected, result);
        verify(tokenManager).issue(principal);
    }

    @Test
    public void refreshRejectsInvalidRefreshToken() {
        // 1. Precondiciones
        when(tokenManager.parseRefreshToken(REFRESH_TOKEN)).thenReturn(Optional.empty());

        // 2. Una única invocación al caso de uso
        final InvalidCredentialsException exception = assertThrows(InvalidCredentialsException.class,
                () -> authenticationService.refresh(REFRESH_TOKEN));

        // 3. Postcondiciones
        assertEquals(401, exception.getStatusCode());
    }

    private AuthenticationPrincipal principal() {
        return new AuthenticationPrincipal(UUID.randomUUID(), EMAIL, List.of("ROLE_MEDIC"));
    }

    private AuthenticationTokens tokens() {
        return new AuthenticationTokens("access", "refresh", "Bearer", 900);
    }
}
