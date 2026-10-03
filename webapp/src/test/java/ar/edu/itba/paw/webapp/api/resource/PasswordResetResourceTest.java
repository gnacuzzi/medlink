package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.webapp.api.dto.PasswordResetConfirmationDto;
import ar.edu.itba.paw.webapp.api.dto.PasswordResetRequestDto;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class PasswordResetResourceTest {

    private PasswordResetService passwordResetService;
    private PasswordResetResource resource;

    @Before
    public void setUp() {
        passwordResetService = mock(PasswordResetService.class);
        resource = new PasswordResetResource(passwordResetService);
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
    public void confirmationUsesOnlyTokenAndPassword() {
        final PasswordResetConfirmationDto request = new PasswordResetConfirmationDto();
        request.setToken("reset-token");
        request.setPassword("new-password");
        request.setRepeatPassword("new-password");

        final Response response = resource.confirmReset(request);

        assertEquals(204, response.getStatus());
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
        verify(passwordResetService).confirmReset("reset-token", "new-password");
    }
}
