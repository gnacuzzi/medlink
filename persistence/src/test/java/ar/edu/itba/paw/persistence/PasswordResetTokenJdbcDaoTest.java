package ar.edu.itba.paw.persistence;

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

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class PasswordResetTokenJdbcDaoTest {
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordResetTokenJdbcDao passwordResetTokenJdbcDao;

    @Autowired
    private DataSource ds;

    // Test constants
    private static final String ID_NUMBER = "DNI123456";
    private static final String FIRST_NAME = "Test";
    private static final String LAST_NAME = "User";
    private static final LocalDate DATE_OF_BIRTH = LocalDate.of(1990, 1, 1);
    private static final String EMAIL = "test@example.com";
    private static final String MOBILE = "1234567890";
    private static final String PASSWORD_HASH = "$2a$10$hashedpassword";
    private static final String TEST_TOKEN = "test-token-123";

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    private UUID insertTestUser(String idNumber, String email, String mobile) {
        UUID userId = UUID.randomUUID();

        String userSql = "INSERT INTO users (id, id_number, first_name, last_name, date_of_birth, email, mobile, password_hash) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try {
            PreparedStatement ps = jdbcTemplate.getDataSource().getConnection().prepareStatement(userSql);
            ps.setString(1, userId.toString());
            ps.setString(2, idNumber);
            ps.setString(3, FIRST_NAME);
            ps.setString(4, LAST_NAME);
            ps.setDate(5, java.sql.Date.valueOf(DATE_OF_BIRTH));
            ps.setString(6,  email);
            ps.setString(7, mobile);
            ps.setString(8, PASSWORD_HASH);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        
        return userId;
    }

    private void insertTestPasswordResetToken(UUID userId, String token, LocalDateTime expiresAt, LocalDateTime usedAt) {
        String tokenSql = "INSERT INTO password_reset_tokens (token, user_id, expires_at, used_at) VALUES (?, ?, ?, ?)";
        
        try {
            PreparedStatement ps = jdbcTemplate.getDataSource().getConnection().prepareStatement(tokenSql);
            ps.setString(1, token);
            ps.setString(2, userId.toString());
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(expiresAt));
            if (usedAt != null) {
                ps.setTimestamp(4, java.sql.Timestamp.valueOf(usedAt));
            } else {
                ps.setNull(4, java.sql.Types.TIMESTAMP);
            }
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @Rollback
    public void testCreate(){
        // 1. Precondiciones - Insert user directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        String token = TEST_TOKEN + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

        // 2. Ejercitar la class under test
        passwordResetTokenJdbcDao.create(userId, token, expiresAt);

        //3. Postcondiciones - Verify token was created in database
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM password_reset_tokens WHERE token = ? AND user_id = ?", 
            Integer.class, 
            token, userId.toString()
        );
        assertEquals(Integer.valueOf(1), count);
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
        // 1. Precondiciones - Insert user and valid token directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        String token = TEST_TOKEN + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24); // Future expiration
        insertTestPasswordResetToken(userId, token, expiresAt, null); // Not used

        // 2. Ejercitar la class under test
        PasswordResetToken foundToken = passwordResetTokenJdbcDao.findValidByToken(token, LocalDateTime.now());

        //3. Postcondiciones
        assertNotNull(foundToken);
        assertEquals(token, foundToken.getToken());
        assertEquals(userId, foundToken.getUserId());
        assertNotNull(foundToken.getExpiresAt());
        assertNull(foundToken.getUsedAt());
    }

    @Test
    @Rollback
    public void testFindValidByTokenExpired(){
        // 1. Precondiciones - Insert user and expired token
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        String expiredToken = "expired-" + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime expiredAt = LocalDateTime.now().minusHours(1); // Past expiration
        insertTestPasswordResetToken(userId, expiredToken, expiredAt, null);

        // 2. Ejercitar la class under test
        PasswordResetToken expiredResult = passwordResetTokenJdbcDao.findValidByToken(expiredToken, LocalDateTime.now());

        //3. Postcondiciones
        assertNull(expiredResult);
    }

    @Test
    @Rollback
    public void testFindValidByTokenNonExistent(){
        // 1. Precondiciones - No setup needed, testing non-existent token
        String nonExistentToken = "nonexistent-" + UUID.randomUUID().toString().substring(0, 8);

        // 2. Ejercitar la class under test
        PasswordResetToken nonExistentResult = passwordResetTokenJdbcDao.findValidByToken(nonExistentToken, LocalDateTime.now());

        //3. Postcondiciones
        assertNull(nonExistentResult);
    }

    @Test
    @Rollback
    public void testMarkUsed(){
        // 1. Precondiciones - Insert user and valid token directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        String token = TEST_TOKEN + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);
        insertTestPasswordResetToken(userId, token, expiresAt, null); // Not used initially
        LocalDateTime usedAt = LocalDateTime.now();

        // 2. Ejercitar la class under test
        passwordResetTokenJdbcDao.markUsed(token, usedAt);

        //3. Postcondiciones - Token should no longer be valid for future use
        PasswordResetToken afterMark = passwordResetTokenJdbcDao.findValidByToken(token, LocalDateTime.now());
        assertNull(afterMark);
        LocalDateTime dbUsedAt = jdbcTemplate.queryForObject(
            "SELECT used_at FROM password_reset_tokens WHERE token = ?",
            (rs, rowNum) -> rs.getTimestamp("used_at") != null ? rs.getTimestamp("used_at").toLocalDateTime() : null,
            token
        );
        assertNotNull(dbUsedAt);
    }

    @Test
    @Rollback
    public void testDeleteExpired(){
        // 1. Precondiciones - Insert multiple tokens with different states
        UUID userId1 = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID userId2 = insertTestUser("DNI654321", "user2@example.com", "0987654321");
        
        String validToken = "valid-" + UUID.randomUUID().toString().substring(0, 8);
        String expiredToken = "expired-" + UUID.randomUUID().toString().substring(0, 8);
        String usedToken = "used-" + UUID.randomUUID().toString().substring(0, 8);
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime futureExpiry = now.plusHours(24);
        LocalDateTime pastExpiry = now.minusHours(1);
        
        insertTestPasswordResetToken(userId1, validToken, futureExpiry, null);
        
        insertTestPasswordResetToken(userId1, expiredToken, pastExpiry, null);
        
        insertTestPasswordResetToken(userId2, usedToken, futureExpiry, now.minusMinutes(30));
        
        Integer countBefore = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM password_reset_tokens WHERE token IN (?, ?, ?)", 
            Integer.class, 
            validToken, expiredToken, usedToken
        );
        assertEquals(Integer.valueOf(3), countBefore);

        // 2. Ejercitar la class under test
        passwordResetTokenJdbcDao.deleteExpired(now);

        //3. Postcondiciones - Only valid unused token should remain
        Integer countAfter = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM password_reset_tokens WHERE token IN (?, ?, ?)", 
            Integer.class, 
            validToken, expiredToken, usedToken
        );
        assertEquals(Integer.valueOf(1), countAfter);
        Integer validTokenCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM password_reset_tokens WHERE token = ?", 
            Integer.class, 
            validToken
        );
        assertEquals(Integer.valueOf(1), validTokenCount);
    }


}
