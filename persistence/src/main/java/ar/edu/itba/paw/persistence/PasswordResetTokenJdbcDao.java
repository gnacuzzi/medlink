package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PasswordResetTokenDao;
import ar.edu.itba.paw.model.PasswordResetToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

//@Repository
public class PasswordResetTokenJdbcDao implements PasswordResetTokenDao {


    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetTokenJdbcDao.class);

    private final JdbcTemplate jdbcTemplate;

    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<PasswordResetToken> ROW_MAPPER = (rs, rowNum) -> {
        PasswordResetToken token = new PasswordResetToken();
        token.setUserId(UUID.fromString(rs.getString("user_id")));
        token.setToken(rs.getString("token"));
        token.setExpiresAt(rs.getTimestamp("expires_at").toLocalDateTime());
        token.setUsedAt(rs.getTimestamp("used_at") != null ? rs.getTimestamp("used_at").toLocalDateTime() : null);
        token.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return token;
    };

    //@Autowired
    public PasswordResetTokenJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("password_reset_tokens")
                .usingColumns("user_id", "token", "expires_at", "used_at");
    }

    @Override
    public void create(UUID userId, String token, LocalDateTime expiresAt) {
        final Map<String, Object> args = new HashMap<>();
        args.put("user_id", userId);
        args.put("token", token);
        args.put("expires_at", expiresAt);
        args.put("used_at", null);

        jdbcInsert.execute(args);
    }

    @Override
    public PasswordResetToken findValidByToken(String token, LocalDateTime now) {
        final String sql =
                "SELECT token, user_id, created_at, expires_at, used_at " +
                        "FROM password_reset_tokens " +
                        "WHERE token = ? AND used_at IS NULL AND expires_at > ?";

        final Object[] params = new Object[] { token.trim(), now };
        final int[] types = new int[] { java.sql.Types.VARCHAR, java.sql.Types.TIMESTAMP };

        var list = jdbcTemplate.query(sql, params, types, ROW_MAPPER);

        LOGGER.info("[DBG] Queried for token={} (len={}), using time={}, found {} results",
                token, token != null ? token.length() : -1, now, list.size());

        return list.isEmpty() ? null : list.get(0);
    }



    @Override
    public void markUsed(String token, LocalDateTime usedAt) {
        final String query = "UPDATE password_reset_tokens SET used_at = ? WHERE token = ?";
        final Object[] params = new Object[] { usedAt, token };
        final int[] types = new int[] { java.sql.Types.TIMESTAMP, java.sql.Types.VARCHAR };

        jdbcTemplate.update(query, params, types);
    }

    @Override
    public void deleteExpired(LocalDateTime now) {
        final String query = "DELETE FROM password_reset_tokens WHERE expires_at <= ? OR used_at IS NOT NULL";
        final Object[] params = new Object[] { now };
        final int[] types = new int[] { java.sql.Types.TIMESTAMP };

        jdbcTemplate.update(query, params, types);
    }

    @Override
    public UUID lastRequestUserIdByEmail(String email) {
        final String query = "SELECT prt.user_id FROM password_reset_tokens prt " +
                "JOIN users u ON prt.user_id = u.id " +
                "WHERE u.email = ? " +
                "ORDER BY prt.created_at DESC LIMIT 1";
        final Object[] params = new Object[] { email };
        final int[] types = new int[] { java.sql.Types.VARCHAR };

        final var list = jdbcTemplate.query(query, params, types, (rs, rowNum) -> UUID.fromString(rs.getString("user_id")));
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }
}
