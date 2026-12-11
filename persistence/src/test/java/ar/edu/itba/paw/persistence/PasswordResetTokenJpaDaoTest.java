package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PasswordResetTokenDao;
import ar.edu.itba.paw.model.PasswordResetToken;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.insertTestPasswordResetToken;
import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class PasswordResetTokenJpaDaoTest {
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordResetTokenDao passwordResetTokenDao;

    @Autowired
    private DataSource ds;

    @PersistenceContext
    private EntityManager em;

    private static final String ID_NUMBER = "DNI123456";
    private static final String FIRST_NAME = "Test";
    private static final String LAST_NAME = "User";
    private static final String EMAIL = "test@example.com";
    private static final String MOBILE = "1234567890";
    private static final String TEST_TOKEN = "test-token-123";

    private static final String TEST_ID_NUMBER_2 = "DNI654321";
    private static final String TEST_USER_2 = "user";
    private static final String TEST_EMAIL_2 = "user2@example.com";
    private static final String TEST_MOBILE_2 = "0987654321";

    private static final String EXPIRED_PREFIX = "expired-";
    private static final String NONEXISTENT_PREFIX = "nonexistent-";
    private static final String VALID_PREFIX = "valid-";
    private static final String USED_PREFIX = "used-";

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    private UUID getUserId1() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT id FROM users WHERE email = ?",
                        String.class,
                        "albert@example.com"
                )
        );
    }

    private UUID getUserId2() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT id FROM users WHERE email = ?",
                        String.class,
                        "marie@example.com"
                )
        );
    }

    @Test
    @Rollback
    public void testCreate(){
        // 1. Precondiciones
        UUID userId = getUserId1();
        String token = TEST_TOKEN + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

        // 2. Ejercitar la class under test
        passwordResetTokenDao.create(userId, token, expiresAt);
        em.flush();

        //3. Postcondiciones
        TestUtils.assertRowCount(jdbcTemplate, 1, "password_reset_tokens",
                "token = ? AND user_id = ?", token, userId);
        PasswordResetToken createdToken = jdbcTemplate.queryForObject(
                "SELECT * FROM password_reset_tokens WHERE token = ?",
                (rs, rowNum) -> {
                    PasswordResetToken prt = new PasswordResetToken();
                    prt.setToken(rs.getString("token"));
                    prt.setUserId(UUID.fromString(rs.getString("user_id")));
                    prt.setExpiresAt(rs.getTimestamp("expires_at").toLocalDateTime());
                    prt.setUsedAt(rs.getTimestamp("used_at") != null ? rs.getTimestamp("used_at").toLocalDateTime() : null);
                    return prt;
                },
                token
        );
        assertNotNull(createdToken);
        assertEquals(token, createdToken.getToken());
        assertEquals(userId, createdToken.getUserId());
        assertNotNull(createdToken.getExpiresAt());
        assertNull(createdToken.getUsedAt());
    }

    @Test
    @Rollback
    public void testFindValidByToken(){
        // 1. Precondiciones
        UUID userId = getUserId1();
        String token = TEST_TOKEN + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);
        insertTestPasswordResetToken(jdbcTemplate, userId, token, expiresAt, null);

        // 2. Ejercitar la class under test
        Optional<PasswordResetToken> foundTokenOpt = passwordResetTokenDao.findValidByToken(token, LocalDateTime.now());

        //3. Postcondiciones
        assertTrue(foundTokenOpt.isPresent());
        PasswordResetToken foundToken = foundTokenOpt.get();
        assertEquals(token, foundToken.getToken());
        assertEquals(userId, foundToken.getUserId());
        assertNotNull(foundToken.getExpiresAt());
        assertNull(foundToken.getUsedAt());
    }

    @Test
    @Rollback
    public void testFindValidByTokenExpired(){
        // 1. Precondiciones
        UUID userId = getUserId1();
        String expiredToken = "expired-" + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime expiredAt = LocalDateTime.now().minusHours(1); // Past expiration
        insertTestPasswordResetToken(jdbcTemplate, userId, expiredToken, expiredAt, null);

        // 2. Ejercitar la class under test
        Optional<PasswordResetToken> expiredResult = passwordResetTokenDao.findValidByToken(expiredToken, LocalDateTime.now());

        //3. Postcondiciones
        assertFalse(expiredResult.isPresent());
    }

    @Test
    @Rollback
    public void testFindValidByTokenNonExistent(){
        // 1. Precondiciones
        String nonExistentToken = NONEXISTENT_PREFIX + UUID.randomUUID().toString().substring(0, 8);

        // 2. Ejercitar la class under test
        Optional<PasswordResetToken> nonExistentResult = passwordResetTokenDao.findValidByToken(nonExistentToken, LocalDateTime.now());

        //3. Postcondiciones
        assertFalse(nonExistentResult.isPresent());
    }

    @Test
    @Rollback
    public void marksAnUnusedTokenAsUsed() {
        UUID userId = getUserId1();
        String token = TEST_TOKEN + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime usedAt = LocalDateTime.now().withNano(0);
        insertTestPasswordResetToken(jdbcTemplate, userId, token, usedAt.plusHours(24), null);

        boolean claimed = passwordResetTokenDao.markUsedIfValid(token, usedAt);

        assertTrue(claimed);
        assertEquals(usedAt, getStoredUsedAt(token));
    }

    @Test
    @Rollback
    public void rejectsAnAlreadyUsedTokenAndPreservesItsTimestamp() {
        UUID userId = getUserId1();
        String token = USED_PREFIX + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime usedAt = LocalDateTime.now().withNano(0).minusMinutes(1);
        insertTestPasswordResetToken(jdbcTemplate, userId, token, usedAt.plusHours(24), usedAt);

        boolean claimed = passwordResetTokenDao.markUsedIfValid(token, usedAt.plusMinutes(1));

        assertFalse(claimed);
        assertEquals(usedAt, getStoredUsedAt(token));
    }

    @Test
    @Rollback
    public void invalidatesOnlyUsableTokensForTheGivenUser() {
        UUID userId = getUserId1();
        LocalDateTime now = LocalDateTime.now().withNano(0);
        LocalDateTime future = now.plusHours(1);
        LocalDateTime past = now.minusMinutes(1);
        insertTestPasswordResetToken(jdbcTemplate, userId, "invalidate-active", future, null);
        insertTestPasswordResetToken(jdbcTemplate, userId, "invalidate-used", future, past);
        insertTestPasswordResetToken(jdbcTemplate, userId, "invalidate-expired", past, null);
        insertTestPasswordResetToken(jdbcTemplate, getUserId2(), "invalidate-other-user", future, null);

        passwordResetTokenDao.invalidateUnused(userId, now);

        assertEquals(now, getStoredUsedAt("invalidate-active"));
        assertEquals(past, getStoredUsedAt("invalidate-used"));
        assertNull(getStoredUsedAt("invalidate-expired"));
        assertNull(getStoredUsedAt("invalidate-other-user"));
    }

    private LocalDateTime getStoredUsedAt(String token) {
        return jdbcTemplate.queryForObject(
                "SELECT used_at FROM password_reset_tokens WHERE token = ?",
                (rs, rowNum) -> rs.getTimestamp("used_at") != null ? rs.getTimestamp("used_at").toLocalDateTime() : null,
                token
        );
    }

    @Test
    @Rollback
    public void testDeleteExpired(){
        // 1. Precondiciones
        UUID userId1 = getUserId1();
        UUID userId2 = getUserId2();

        String validToken = VALID_PREFIX + UUID.randomUUID().toString().substring(0, 8);
        String expiredToken = EXPIRED_PREFIX + UUID.randomUUID().toString().substring(0, 8);
        String usedToken = USED_PREFIX + UUID.randomUUID().toString().substring(0, 8);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime futureExpiry = now.plusHours(24);
        LocalDateTime pastExpiry = now.minusHours(1);

        insertTestPasswordResetToken(jdbcTemplate, userId1, validToken, futureExpiry, null);

        insertTestPasswordResetToken(jdbcTemplate, userId1, expiredToken, pastExpiry, null);

        insertTestPasswordResetToken(jdbcTemplate, userId2, usedToken, futureExpiry, now.minusMinutes(30));

        TestUtils.assertRowCount(jdbcTemplate, 3, "password_reset_tokens",
                "token IN (?, ?, ?)", validToken, expiredToken, usedToken);

        // 2. Ejercitar la class under test
        passwordResetTokenDao.deleteExpired(now);

        //3. Postcondiciones
        TestUtils.assertRowCount(jdbcTemplate, 1, "password_reset_tokens",
                "token IN (?, ?, ?)", validToken, expiredToken, usedToken);
        TestUtils.assertRowCount(jdbcTemplate, 1, "password_reset_tokens", "token = ?", validToken);
    }


}
