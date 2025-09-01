package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.model.Medic;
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

@Repository
public class MedicJdbcDao implements MedicDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    // Base SELECT query to fetch medic along with user details
    private static final String SELECT_QUERY = "SELECT m.id as medic_id, m.license_number, m.specialty, " +
            "m.created_at as medic_created_at, m.updated_at as medic_updated_at, " +
            "m.user_id, u.id_number, u.first_name, u.last_name, u.date_of_birth, u.email, u.mobile, u.password_hash, " +
            "u.created_at as user_created_at, u.updated_at as user_updated_at " +
            "FROM medics m " +
            "INNER JOIN users u ON m.user_id = u.id";

    private final static RowMapper<Medic> ROW_MAPPER = (rs, rowNum) -> {
        User user = new User();
        user.setId(UUID.fromString(rs.getString("user_id")));
        user.setIdNumber(rs.getString("id_number"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        user.setEmail(rs.getString("email"));
        user.setMobile(rs.getString("mobile"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setCreatedAt(rs.getTimestamp("user_created_at").toLocalDateTime());
        user.setUpdatedAt(rs.getTimestamp("user_updated_at").toLocalDateTime());

        Medic medic = new Medic();
        medic.setId(UUID.fromString(rs.getString("medic_id")));
        medic.setUser(user);
        medic.setLicenseNumber(rs.getString("license_number"));
        medic.setSpecialty(rs.getString("specialty"));
        medic.setCreatedAt(rs.getTimestamp("medic_created_at").toLocalDateTime());
        medic.setUpdatedAt(rs.getTimestamp("medic_updated_at").toLocalDateTime());
        return medic;
    };

    @Autowired
    public MedicJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("medics")
                .usingColumns("id", "user_id", "license_number", "specialty");
    }

    @Override
    public Medic findById(final UUID id) {
        final String query = SELECT_QUERY + " WHERE m.id = ?";
        final List<Medic> list = jdbcTemplate.query(query, ROW_MAPPER, id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public Medic findByUserId(final UUID userId) {
        final String query = SELECT_QUERY + " WHERE m.user_id = ?";
        final List<Medic> list = jdbcTemplate.query(query, ROW_MAPPER, userId);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public Medic findByLicenseNumber(final String licenseNumber) {
        final String query = SELECT_QUERY + " WHERE m.license_number = ?";
        final List<Medic> list = jdbcTemplate.query(query, ROW_MAPPER,
                licenseNumber);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<Medic> findBySpecialty(final String specialty) {
        final String query = SELECT_QUERY + " WHERE m.specialty = ?";
        return jdbcTemplate.query(query, ROW_MAPPER, specialty);
    }

    @Override
    public List<Medic> findAll(final String specialty, final String licenseNumber) {
        StringBuilder queryBuilder = new StringBuilder(SELECT_QUERY);
        boolean hasConditions = false;
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();

        if (specialty != null && !specialty.trim().isEmpty()) {
            queryBuilder.append(" WHERE m.specialty = ?");
            params.add(specialty);
            types.add(Types.VARCHAR);
            hasConditions = true;
        }
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" m.license_number = ?");
            params.add(licenseNumber);
            types.add(Types.VARCHAR);
        }

        final String query = queryBuilder.toString();
        return jdbcTemplate.query(query, params.toArray(), types.stream().mapToInt(i -> i).toArray(), ROW_MAPPER);
    }

    @Override
    public Medic create(Medic medic) {
        final Map<String, Object> args = new HashMap<>();
        args.put("user_id", medic.getUser().getId());
        args.put("license_number", medic.getLicenseNumber());
        args.put("specialty", medic.getSpecialty());

        final UUID medicId = UUID.randomUUID();
        args.put("id", medicId);

        jdbcInsert.execute(args);

        return findById(medicId);
    }

    @Override
    public Medic update(final Medic medic) {
        jdbcTemplate.update("UPDATE medics SET license_number = ?, specialty = ? WHERE id = ?",
                medic.getLicenseNumber(), medic.getSpecialty(), medic.getId());
        return findById(medic.getId());
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM medics WHERE id = ?", id);
    }
}
