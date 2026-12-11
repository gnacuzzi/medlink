package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.model.exceptions.InvalidTokenException;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PasswordResetConfirmationServiceImplTest {
    private static final String TOKEN = "reset-token";
    private static final String PASSWORD = "new-password";
    private static final String EMAIL = "patient@example.com";

    private final PasswordResetService reset = mock(PasswordResetService.class);
    private final AuthenticationService authentication = mock(AuthenticationService.class);
    private final PasswordResetConfirmationServiceImpl confirmation =
            new PasswordResetConfirmationServiceImpl(reset, authentication);

    @Test
    public void signsInAfterThePasswordHasBeenReset() {
        final AtomicBoolean resetCompleted = new AtomicBoolean();
        final AuthenticationTokens tokens = new AuthenticationTokens("access", "refresh", "Bearer", 900);
        when(reset.confirmReset(TOKEN, PASSWORD)).thenAnswer(invocation -> {
            resetCompleted.set(true);
            return EMAIL;
        });
        when(authentication.authenticate(EMAIL, PASSWORD)).thenAnswer(invocation -> {
            assertTrue(resetCompleted.get());
            return tokens;
        });

        assertSame(tokens, confirmation.confirmResetAndSignIn(TOKEN, PASSWORD).orElseThrow());
    }

    @Test
    public void completedResetCanSucceedWithoutAnAutomaticSession() {
        when(reset.confirmReset(TOKEN, PASSWORD)).thenReturn(EMAIL);
        when(authentication.authenticate(EMAIL, PASSWORD)).thenThrow(new IllegalStateException("Token service unavailable"));

        assertTrue(confirmation.confirmResetAndSignIn(TOKEN, PASSWORD).isEmpty());
    }

    @Test
    public void invalidResetStillFails() {
        when(reset.confirmReset(TOKEN, PASSWORD)).thenThrow(new InvalidTokenException());

        assertThrows(InvalidTokenException.class, () -> confirmation.confirmResetAndSignIn(TOKEN, PASSWORD));
    }
}
