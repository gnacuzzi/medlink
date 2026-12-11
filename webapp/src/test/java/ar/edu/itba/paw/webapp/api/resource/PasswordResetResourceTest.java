package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.webapp.api.dto.PasswordResetConfirmationDto;
import ar.edu.itba.paw.webapp.api.dto.PasswordResetRequestDto;
import ar.edu.itba.paw.webapp.api.dto.TokenResponseDto;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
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

        final Response response = resource.requestReset(request);

        assertEquals(202, response.getStatus());
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
        verify(passwordResetService).requestReset("patient@example.com");
    }

    @Test
    public void confirmationConsumesResetBeforeReturningFreshSession() {
        final PasswordResetConfirmationDto request = new PasswordResetConfirmationDto();
        request.setToken("reset-token");
        request.setPassword("new-password");
        request.setRepeatPassword("new-password");

        when(passwordResetService.confirmReset("reset-token", "new-password"))
                .thenReturn("patient@example.com");
        when(authenticationService.authenticate("patient@example.com", "new-password"))
                .thenReturn(new AuthenticationTokens("access", "refresh", "Bearer", 900));

        final Response response = resource.confirmReset(request);

        assertEquals(200, response.getStatus());
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
        assertTrue(response.getEntity() instanceof TokenResponseDto);
        final InOrder order = inOrder(passwordResetService, authenticationService);
        order.verify(passwordResetService).confirmReset("reset-token", "new-password");
        order.verify(authenticationService).authenticate("patient@example.com", "new-password");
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
