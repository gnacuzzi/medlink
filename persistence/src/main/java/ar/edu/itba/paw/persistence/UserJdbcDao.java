package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class UserJdbcDao implements UserDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<User> ROW_MAPPER = (rs, rowNum) -> {
        User user = new User();
        user.setId(UUID.fromString(rs.getString("id")));
        user.setIdNumber(rs.getString("id_number"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setEmail(rs.getString("email"));
        user.setMobile(rs.getString("mobile"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(UserRole.fromString(rs.getString("role")));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return user;
    };

    @Autowired
    public UserJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("users")
                .usingColumns("id", "id_number", "first_name", "last_name", "email", "mobile", "password_hash", "role");
    }

    @Override
    public User findById(final UUID id) {
        final List<User> list = jdbcTemplate.query("SELECT * FROM users WHERE id = ?", ROW_MAPPER, id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public User findByEmail(final String email) {
        final List<User> list = jdbcTemplate.query("SELECT * FROM users WHERE email = ?", ROW_MAPPER, email);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public User create(final String idNumber, final String firstName, final String lastName,
            final String email, final String mobile, final String passwordHash, final UserRole role) {
        final Map<String, Object> args = new HashMap<>();
        args.put("id_number", idNumber);
        args.put("first_name", firstName);
        args.put("last_name", lastName);
        args.put("email", email);
        args.put("mobile", mobile);
        args.put("password_hash", passwordHash);
        args.put("role", role.getValue());

        final UUID userId = UUID.randomUUID();
        args.put("id", userId);

        jdbcInsert.execute(args);

        User user = new User(idNumber, firstName, lastName, email, mobile, passwordHash, role);
        user.setId(userId);
        return user;
    }
}
