package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;

import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

//@Repository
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
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        user.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        user.setLocale(rs.getString("locale"));
        return user;
    };

    //@Autowired
    public UserJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("users")
                .usingColumns("id", "id_number", "first_name", "last_name", "date_of_birth", "email", "mobile",
                        "password_hash", "locale");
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
    public User findByEmail(String email) {
        final List<User> list = jdbcTemplate.query("SELECT * FROM users WHERE email = ?", ROW_MAPPER, email);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public List<User> findAll(final String email, final String idNumber, final String mobile) {
        StringBuilder queryBuilder = new StringBuilder("SELECT * FROM users");
        boolean hasConditions = false;
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();

        if (email != null) {
            queryBuilder.append(" WHERE email = ?");
            params.add(email);
            types.add(Types.VARCHAR);
            hasConditions = true;
        }
        if (idNumber != null) {
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" id_number = ?");
            params.add(idNumber);
            types.add(Types.VARCHAR);
            hasConditions = true;
        }
        if (mobile != null) {
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" mobile = ?");
            params.add(mobile);
            types.add(Types.VARCHAR);
        }

        return jdbcTemplate.query(queryBuilder.toString(), params.toArray(), types.stream().mapToInt(i -> i).toArray(),
                ROW_MAPPER);
    }

    @Override
    public User create(User user) {
        final Map<String, Object> args = new HashMap<>();
        args.put("id_number", user.getIdNumber());
        args.put("first_name", user.getFirstName());
        args.put("last_name", user.getLastName());
        args.put("date_of_birth", java.sql.Date.valueOf(user.getDateOfBirth()));
        args.put("email", user.getEmail());
        args.put("mobile", user.getMobile());
        args.put("password_hash", user.getPasswordHash());
        args.put("locale", user.getLocale());

        final UUID userId = UUID.randomUUID();
        args.put("id", userId);

        jdbcInsert.execute(args);

        user.setId(userId);
        return user;
    }

    @Override
    public User update(final User user) {
        final String sql = "UPDATE users SET first_name = ?, last_name = ?, email = ?, mobile = ?, password_hash = ?, locale = ? WHERE id = ?";

        jdbcTemplate.update(sql,
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getMobile(),
                user.getPasswordHash(),
                user.getLocale(),
                user.getId());

        return findById(user.getId());
    }

    @Override
    public User delete(final UUID id) {
        User user = findById(id);
        if (user == null) {
            return null;
        }
        jdbcTemplate.update("DELETE FROM users WHERE id = ?", id);
        return user;
    }

    @Override
    public boolean isPatient(final UUID id) {
        final String sql = "SELECT COUNT(*) FROM patients WHERE user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public boolean isMedic(final UUID id) {
        final String sql = "SELECT COUNT(*) FROM medics WHERE user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public void updatePasswordHash(UUID userId, String newHash) {
        final String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        jdbcTemplate.update(sql, newHash, userId);
    }

    @Override
    public boolean isEmailTaken(final String email, final UUID excludeUserId) {
        final String sql = "SELECT COUNT(*) FROM users WHERE email = ? AND id != ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email, excludeUserId);
        return count != null && count > 0;
    }

    @Override
    public boolean isMobileTaken(final String mobile, final UUID excludeUserId) {
        final String sql = "SELECT COUNT(*) FROM users WHERE mobile = ? AND id != ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, mobile, excludeUserId);
        return count != null && count > 0;
    }

}
