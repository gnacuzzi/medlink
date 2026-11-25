package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.webapp.api.dto.PasswordResetConfirmationDto;
import ar.edu.itba.paw.webapp.api.dto.PasswordResetRequestDto;
import ar.edu.itba.paw.webapp.api.dto.TokenResponseDto;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PasswordResetResourceTest {

    private PasswordResetService passwordResetService;
    private AuthenticationService authenticationService;
    private PasswordResetResource resource;

    @Before
    public void setUp() {
        passwordResetService = mock(PasswordResetService.class);
        authenticationService = mock(AuthenticationService.class);
        resource = new PasswordResetResource(passwordResetService, authenticationService);
    }

    @Test
    public void requestIsAlwaysAcceptedAndDoesNotExposeAccountExistence() {
        final PasswordResetRequestDto request = new PasswordResetRequestDto();
        request.setEmail(" patient@example.com ");

        final List<String> inbox = new ArrayList<>();
        doAnswer(invocation -> {
            String email = invocation.getArgument(0);
            if ("patient@example.com".equals(email)) {
                inbox.add(email);
            }
            return null;
        }).when(passwordResetService).requestReset(nullable(String.class));
        final Response response = resource.requestReset(request);

        request.setEmail("unknown@example.com");
        final Response unknown = resource.requestReset(request);

        assertEquals(202, response.getStatus());
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
        assertEquals(response.getStatus(), unknown.getStatus());
        assertEquals(response.getHeaderString(HttpHeaders.CACHE_CONTROL), unknown.getHeaderString(HttpHeaders.CACHE_CONTROL));
        assertFalse(response.hasEntity());
        assertFalse(unknown.hasEntity());
        assertEquals(List.of("patient@example.com"), inbox);
    }

    @Test
    public void confirmationReturnsSessionForUpdatedPassword() {
        final PasswordResetConfirmationDto request = new PasswordResetConfirmationDto();
        request.setToken("reset-token");
        request.setPassword("new-password");
        request.setRepeatPassword("new-password");

        final Map<String, String> passwords = new HashMap<>(Map.of("patient@example.com", "old-password"));
        when(passwordResetService.confirmReset("reset-token", "new-password")).thenAnswer(invocation -> {
            passwords.put("patient@example.com", invocation.getArgument(1));
            return "patient@example.com";
        });
        when(authenticationService.authenticate("patient@example.com", "new-password")).thenAnswer(invocation -> {
            String email = invocation.getArgument(0);
            if (!passwords.get(email).equals(invocation.<String>getArgument(1))) {
                throw new IllegalStateException("Password was not updated");
            }
            return new AuthenticationTokens("access", "refresh", "Bearer", 900);
        });

        final Response response = resource.confirmReset(request);

        assertEquals(200, response.getStatus());
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
        TokenResponseDto session = (TokenResponseDto) response.getEntity();
        assertEquals("access", response.getHeaderString("X-Access-Token"));
        assertEquals("refresh", response.getHeaderString("X-Refresh-Token"));
        assertEquals("Bearer", session.getTokenType());
        assertEquals(900, session.getExpiresIn());
    }

    @Test
    public void completedResetFallsBackToManualLoginWhenSessionEmissionFails() {
        final PasswordResetConfirmationDto request = new PasswordResetConfirmationDto();
        request.setToken("reset-token");
        request.setPassword("new-password");
        request.setRepeatPassword("new-password");
        when(passwordResetService.confirmReset("reset-token", "new-password"))
                .thenReturn("patient@example.com");
        when(authenticationService.authenticate("patient@example.com", "new-password"))
                .thenThrow(new IllegalStateException("token service unavailable"));

        final Response response = resource.confirmReset(request);

        assertEquals(204, response.getStatus());
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
    }
}
