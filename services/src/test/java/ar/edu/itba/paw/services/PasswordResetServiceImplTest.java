package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.PasswordResetTokenDao;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.PasswordResetToken;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.InvalidTokenException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PasswordResetServiceImplTest {

    private static final String EMAIL = "patient@example.com";
    private static final String VALID_TOKEN = "valid-token-123";
    private static final String NEW_PASSWORD = "newPassword123";
    private static final String HASHED_PASSWORD = "$2a$10$hashedPassword";
    private static final UUID USER_ID = UUID.randomUUID();

    @Mock private PasswordResetTokenDao passwordResetTokenDao;
    @Mock private UserDao userDao;
    @Mock private EmailService emailService;
    @Mock private PasswordEncoder passwordEncoder;

    private PasswordResetServiceImpl passwordResetService;

    @Before
    public void setUp() {
        passwordResetService = new PasswordResetServiceImpl(
                passwordResetTokenDao, userDao, emailService, passwordEncoder,
                new ApplicationUrlBuilder("https://example.test/paw2025b-09"));
    }

    @Test
    public void requestResetCreatesTokenAndSendsSpaLinkForKnownEmail() {
        final User user = new User();
        user.setId(USER_ID);
        user.setLocale("es");
        when(userDao.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        passwordResetService.requestReset(EMAIL);

        verify(passwordResetTokenDao).deleteExpired(any(LocalDateTime.class));
        verify(passwordResetTokenDao).create(eq(USER_ID), any(String.class), any(LocalDateTime.class));
        verify(emailService).sendPasswordReset(
                eq(EMAIL),
                org.mockito.ArgumentMatchers.matches("https://example\\.test/paw2025b-09/reset-password\\?token=.+"),
                eq("es"));
    }

    @Test
    public void requestResetIsNeutralForUnknownEmail() {
        when(userDao.findByEmail(EMAIL)).thenReturn(Optional.empty());

        passwordResetService.requestReset(EMAIL);

        verify(passwordResetTokenDao, never()).create(any(), any(), any());
        verify(emailService, never()).sendPasswordReset(any(), any(), any());
    }

    @Test
    public void confirmResetUpdatesPasswordAndConsumesToken() {
        final PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUserId(USER_ID);
        resetToken.setToken(VALID_TOKEN);
        when(passwordResetTokenDao.findValidByToken(eq(VALID_TOKEN), any(LocalDateTime.class)))
                .thenReturn(Optional.of(resetToken));
        final User user = new User();
        user.setEmail(EMAIL);
        when(userDao.findById(USER_ID)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(NEW_PASSWORD)).thenReturn(HASHED_PASSWORD);

        final String email = passwordResetService.confirmReset(VALID_TOKEN, NEW_PASSWORD);

        assertEquals(EMAIL, email);
        verify(userDao).updatePasswordHash(USER_ID, HASHED_PASSWORD);
        verify(passwordResetTokenDao).markUsed(eq(VALID_TOKEN), any(LocalDateTime.class));
    }

    @Test
    public void confirmResetRejectsInvalidExpiredOrUsedTokenWithoutUpdatingPassword() {
        when(passwordResetTokenDao.findValidByToken(eq(VALID_TOKEN), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());

        assertThrows(InvalidTokenException.class,
                () -> passwordResetService.confirmReset(VALID_TOKEN, NEW_PASSWORD));

        verify(userDao, never()).updatePasswordHash(any(), any());
        verify(passwordResetTokenDao, never()).markUsed(any(), any());
    }

    @Test
    public void confirmResetRejectsBlankTokenBeforeQueryingPersistence() {
        assertThrows(InvalidTokenException.class,
                () -> passwordResetService.confirmReset(" ", NEW_PASSWORD));

        verify(passwordResetTokenDao, never()).findValidByToken(any(), any());
    }

    @Test
    public void confirmResetRejectsBlankPasswordBeforeQueryingPersistence() {
        assertThrows(InvalidTokenException.class,
                () -> passwordResetService.confirmReset(VALID_TOKEN, " "));

        verify(passwordResetTokenDao, never()).findValidByToken(any(), any());
    }

    @Test
    public void consumedTokenCannotBeUsedTwice() {
        final PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUserId(USER_ID);
        when(passwordResetTokenDao.findValidByToken(eq(VALID_TOKEN), any(LocalDateTime.class)))
                .thenReturn(Optional.of(resetToken), Optional.empty());
        final User user = new User();
        user.setEmail(EMAIL);
        when(userDao.findById(USER_ID)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(NEW_PASSWORD)).thenReturn(HASHED_PASSWORD);

        passwordResetService.confirmReset(VALID_TOKEN, NEW_PASSWORD);
        assertThrows(InvalidTokenException.class,
                () -> passwordResetService.confirmReset(VALID_TOKEN, NEW_PASSWORD));

        verify(userDao, times(1)).updatePasswordHash(USER_ID, HASHED_PASSWORD);
        verify(passwordResetTokenDao, times(1)).markUsed(eq(VALID_TOKEN), any(LocalDateTime.class));
    }
}
