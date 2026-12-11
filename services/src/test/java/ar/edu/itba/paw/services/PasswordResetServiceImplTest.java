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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PasswordResetServiceImplTest {

    private static final String EMAIL = "patient@example.com";
    private static final String VALID_TOKEN = "valid-token-123";
    private static final String NEW_PASSWORD = "newPassword123";
    private static final String HASHED_PASSWORD = "$2a$10$hashedPassword";
    private static final String ORIGINAL_HASH = "original-hash";
    private static final UUID USER_ID = UUID.randomUUID();

    @Mock private UserDao userDao;
    @Mock private EmailService emailService;
    @Mock private PasswordEncoder passwordEncoder;

    private PasswordResetServiceImpl passwordResetService;
    private final TokenStore tokens = new TokenStore();
    private final List<ResetEmail> inbox = new ArrayList<>();

    @Before
    public void setUp() {
        passwordResetService = new PasswordResetServiceImpl(
                tokens, userDao, emailService, passwordEncoder,
                new ApplicationUrlBuilder("https://example.test/paw2025b-09"));
    }

    @Test
    public void requestResetCreatesTokenAndSendsSpaLinkForKnownEmail() {
        final User user = new User();
        user.setId(USER_ID);
        user.setLocale("es");
        user.setEmail(EMAIL);
        when(userDao.findByIdForUpdate(USER_ID)).thenReturn(Optional.of(user));
        when(userDao.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        givenResetInbox();
        tokens.create(USER_ID, "expired", LocalDateTime.now().minusMinutes(1));
        LocalDateTime before = LocalDateTime.now();

        passwordResetService.requestReset(EMAIL);

        assertEquals(1, tokens.entries.size());
        PasswordResetToken issued = tokens.entries.values().iterator().next();
        assertFalse(issued.getToken().isBlank());
        assertEquals(USER_ID, issued.getUserId());
        assertNull(issued.getUsedAt());
        assertFalse(issued.getExpiresAt().isBefore(before.plusHours(24)));
        assertFalse(issued.getExpiresAt().isAfter(LocalDateTime.now().plusHours(24)));
        assertEquals(List.of(new ResetEmail(EMAIL,
                "https://example.test/paw2025b-09/reset-password?token=" + issued.getToken(), "es")), inbox);
    }

    @Test
    public void requestResetIsNeutralForUnknownEmail() {
        when(userDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
        givenResetInbox();

        passwordResetService.requestReset(EMAIL);

        assertTrue(tokens.entries.isEmpty());
        assertTrue(inbox.isEmpty());
    }

    @Test
    public void confirmResetUpdatesPasswordAndConsumesToken() {
        tokens.create(USER_ID, VALID_TOKEN, LocalDateTime.now().plusHours(1));
        final User user = givenStoredUser();
        when(passwordEncoder.encode(NEW_PASSWORD)).thenReturn(HASHED_PASSWORD);

        final String email = passwordResetService.confirmReset(VALID_TOKEN, NEW_PASSWORD);

        assertEquals(EMAIL, email);
        assertEquals(HASHED_PASSWORD, user.getPasswordHash());
        assertNotNull(tokens.entries.get(VALID_TOKEN).getUsedAt());
    }

    @Test
    public void confirmResetLeavesPasswordIntactIfTokenWasConsumedAfterReadingIt() {
        tokens.create(USER_ID, VALID_TOKEN, LocalDateTime.now().plusHours(1));
        final User user = givenStoredUser();
        when(passwordEncoder.encode(NEW_PASSWORD)).thenAnswer(invocation -> {
            tokens.markUsedIfValid(VALID_TOKEN, LocalDateTime.now());
            return HASHED_PASSWORD;
        });

        assertThrows(InvalidTokenException.class, () -> passwordResetService.confirmReset(VALID_TOKEN, NEW_PASSWORD));
        assertEquals(ORIGINAL_HASH, user.getPasswordHash());
    }

    @Test
    public void confirmResetRejectsInvalidExpiredOrUsedTokenWithoutUpdatingPassword() {
        final User user = givenStoredUser();
        LocalDateTime usedAt = LocalDateTime.now().minusMinutes(1);
        tokens.create(USER_ID, "expired", usedAt);
        tokens.create(USER_ID, "used", LocalDateTime.now().plusHours(1));
        tokens.markUsedIfValid("used", usedAt);

        for (String invalid : List.of("missing", "expired", "used")) {
            assertThrows(InvalidTokenException.class, () -> passwordResetService.confirmReset(invalid, NEW_PASSWORD));
        }

        assertEquals(ORIGINAL_HASH, user.getPasswordHash());
        assertNull(tokens.entries.get("expired").getUsedAt());
        assertEquals(usedAt, tokens.entries.get("used").getUsedAt());
    }

    @Test
    public void confirmResetRejectsBlankToken() {
        assertThrows(InvalidTokenException.class,
                () -> passwordResetService.confirmReset(" ", NEW_PASSWORD));

    }

    @Test
    public void confirmResetRejectsBlankPasswordAndLeavesTokenUsable() {
        tokens.create(USER_ID, VALID_TOKEN, LocalDateTime.now().plusHours(1));
        final User user = givenStoredUser();
        assertThrows(InvalidTokenException.class,
                () -> passwordResetService.confirmReset(VALID_TOKEN, " "));

        assertEquals(ORIGINAL_HASH, user.getPasswordHash());
        assertNull(tokens.entries.get(VALID_TOKEN).getUsedAt());
    }

    @Test
    public void consumedTokenCannotBeUsedTwice() {
        tokens.create(USER_ID, VALID_TOKEN, LocalDateTime.now().plusHours(1));
        final User user = givenStoredUser();
        when(passwordEncoder.encode(NEW_PASSWORD)).thenReturn(HASHED_PASSWORD);

        passwordResetService.confirmReset(VALID_TOKEN, NEW_PASSWORD);
        LocalDateTime usedAt = tokens.entries.get(VALID_TOKEN).getUsedAt();
        assertNotNull(usedAt);
        assertThrows(InvalidTokenException.class,
                () -> passwordResetService.confirmReset(VALID_TOKEN, "differentPassword"));

        assertEquals(HASHED_PASSWORD, user.getPasswordHash());
        assertEquals(usedAt, tokens.entries.get(VALID_TOKEN).getUsedAt());
    }

    @Test
    public void confirmResetRevokesOtherLinksForTheSameAccount() {
        final LocalDateTime expiry = LocalDateTime.now().plusHours(1);
        tokens.create(USER_ID, "older", expiry);
        tokens.create(USER_ID, VALID_TOKEN, expiry);
        tokens.create(UUID.randomUUID(), "another-account", expiry);
        final User user = givenStoredUser();
        when(passwordEncoder.encode(NEW_PASSWORD)).thenReturn(HASHED_PASSWORD);

        passwordResetService.confirmReset(VALID_TOKEN, NEW_PASSWORD);

        assertThrows(InvalidTokenException.class,
                () -> passwordResetService.confirmReset("older", "differentPassword"));
        assertEquals(HASHED_PASSWORD, user.getPasswordHash());
        assertTrue(tokens.findValidByToken("another-account", LocalDateTime.now()).isPresent());
    }

    private User givenStoredUser() {
        User user = new User();
        user.setId(USER_ID);
        user.setEmail(EMAIL);
        user.setPasswordHash(ORIGINAL_HASH);
        lenient().when(userDao.findByIdForUpdate(USER_ID)).thenReturn(Optional.of(user));
        lenient().doAnswer(invocation -> {
            user.setPasswordHash(invocation.getArgument(1));
            return null;
        }).when(userDao).updatePasswordHash(eq(USER_ID), nullable(String.class));
        return user;
    }

    private void givenResetInbox() {
        lenient().doAnswer(invocation -> {
            inbox.add(new ResetEmail(invocation.getArgument(0), invocation.getArgument(1), invocation.getArgument(2)));
            return null;
        }).when(emailService).sendPasswordReset(nullable(String.class), nullable(String.class), nullable(String.class));
    }

    private record ResetEmail(String recipient, String link, String locale) { }

    private static final class TokenStore implements PasswordResetTokenDao {
        private final Map<String, PasswordResetToken> entries = new HashMap<>();

        @Override
        public void create(UUID userId, String token, LocalDateTime expiresAt) {
            PasswordResetToken entry = new PasswordResetToken();
            entry.setToken(token);
            entry.setUserId(userId);
            entry.setExpiresAt(expiresAt);
            entries.put(token, entry);
        }

        @Override
        public Optional<PasswordResetToken> findValidByToken(String token, LocalDateTime now) {
            return Optional.ofNullable(entries.get(token))
                    .filter(entry -> !entry.isUsed() && entry.getExpiresAt().isAfter(now));
        }

        @Override
        public boolean markUsedIfValid(String token, LocalDateTime usedAt) {
            Optional<PasswordResetToken> entry = findValidByToken(token, usedAt);
            entry.ifPresent(value -> value.setUsedAt(usedAt));
            return entry.isPresent();
        }

        @Override
        public void invalidateUnused(UUID userId, LocalDateTime usedAt) {
            entries.values().stream()
                    .filter(entry -> userId.equals(entry.getUserId()))
                    .filter(entry -> !entry.isUsed() && entry.getExpiresAt().isAfter(usedAt))
                    .forEach(entry -> entry.setUsedAt(usedAt));
        }

        @Override
        public void deleteExpired(LocalDateTime now) {
            entries.values().removeIf(entry -> !entry.getExpiresAt().isAfter(now));
        }
    }
}
