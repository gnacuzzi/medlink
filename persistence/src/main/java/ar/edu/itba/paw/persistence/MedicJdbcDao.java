package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.User;

import ar.edu.itba.paw.model.PaginatedResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;

import java.sql.Types;
import java.time.LocalTime;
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
            "m.name, m.address, m.city, m.postal_code, m.country, m.appointment_duration, " +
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

        medic.setName(rs.getString("name"));
        medic.setAddress(rs.getString("address"));
        medic.setCity(rs.getString("city"));
        medic.setPostalCode(rs.getString("postal_code"));
        medic.setCountry(rs.getString("country"));
        if (rs.getTime("appointment_duration") != null) {
            medic.setAppointmentDuration(rs.getTime("appointment_duration").toLocalTime());
        }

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
    public Medic findByUserId(final UUID userId) {
        final String query = SELECT_QUERY + " WHERE m.user_id = ?";
        final List<Medic> list = jdbcTemplate.query(query, ROW_MAPPER, userId);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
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
    public Medic findByEmail(String email) {
        final String query = SELECT_QUERY + " WHERE u.email = ?";
        final List<Medic> list = jdbcTemplate.query(query, ROW_MAPPER, email);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public Medic findByUserId(UUID userId) {
        final String query = SELECT_QUERY + " WHERE m.user_id = ?";
        final List<Medic> list = jdbcTemplate.query(query, ROW_MAPPER, userId);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<Medic> findAll(final UUID userId, final String specialty, final String licenseNumber) {
        StringBuilder queryBuilder = new StringBuilder(SELECT_QUERY);
        boolean hasConditions = false;
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();

        if (userId != null) {
            queryBuilder.append(" WHERE m.user_id = ?");
            params.add(userId);
            types.add(Types.OTHER);
            hasConditions = true;
        }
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
    public PaginatedResult<Medic> findAllPaginated(UUID userId, String specialty, String licenseNumber, int page,
            int pageSize) {
        StringBuilder baseQueryBuilder = new StringBuilder(SELECT_QUERY);
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();

        boolean hasConditions = addFiltersToQuery(baseQueryBuilder, params, types, userId, specialty, licenseNumber);

        String countQuery = "SELECT COUNT(*) FROM medics m INNER JOIN users u ON m.user_id = u.id";
        if (hasConditions) {
            String whereClause = baseQueryBuilder.toString().substring(baseQueryBuilder.toString().indexOf(" WHERE"));
            countQuery += whereClause;
        }

        Integer totalItemsResult = jdbcTemplate.queryForObject(countQuery, params.toArray(),
                types.stream().mapToInt(i -> i).toArray(), Integer.class);
        int totalItems = (totalItemsResult != null) ? totalItemsResult : 0;

        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        int offset = (page - 1) * pageSize;

        String paginatedQuery = baseQueryBuilder.toString() +
                " ORDER BY m.created_at DESC LIMIT ? OFFSET ?";

        params.add(pageSize);
        params.add(offset);
        types.add(Types.INTEGER);
        types.add(Types.INTEGER);

        List<Medic> medics = jdbcTemplate.query(paginatedQuery, params.toArray(),
                types.stream().mapToInt(i -> i).toArray(), ROW_MAPPER);

        return new PaginatedResult<>(medics, totalItems, pageSize, page, totalPages);
    }

    private boolean addFiltersToQuery(StringBuilder queryBuilder, List<Object> params, List<Integer> types,
            UUID userId, String specialty, String licenseNumber) {
        boolean hasConditions = false;

        if (userId != null) {
            queryBuilder.append(" WHERE m.user_id = ?");
            params.add(userId);
            types.add(Types.OTHER);
            hasConditions = true;
        }
        if (specialty != null && !specialty.trim().isEmpty()) {
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" m.specialty = ?");
            params.add(specialty);
            types.add(Types.VARCHAR);
            hasConditions = true;
        }
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" m.license_number = ?");
            params.add(licenseNumber);
            types.add(Types.VARCHAR);
            hasConditions = true;
        }

        return hasConditions;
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
        // Convert appointmentDuration string to Time object for database storage
        java.sql.Time appointmentTime = null;
        if (medic.getAppointmentDuration() != null) {
            try {
                appointmentTime = java.sql.Time.valueOf(medic.getAppointmentDuration() + ":00");
            } catch (IllegalArgumentException e) {
                // Handle invalid time format gracefully
                appointmentTime = null;
            }
        }

        jdbcTemplate.update(
                "UPDATE medics SET license_number = ?, specialty = ?, address = ?, city = ?, postal_code = ?, country = ?, appointment_duration = ? WHERE id = ?",
                medic.getLicenseNumber(), medic.getSpecialty(), medic.getAddress(), medic.getCity(),
                medic.getPostalCode(), medic.getCountry(), appointmentTime, medic.getId());
        return findById(medic.getId());
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM medics WHERE id = ?", id);
    }

    @Override
    public Medic updateOfficeData(UUID medicId, String name, String address, String city,
            String postalCode, String country, LocalTime appointmentDuration) {
        jdbcTemplate.update(
                "UPDATE medics SET name = ?, address = ?, city = ?, postal_code = ?, country = ?, appointment_duration = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                name, address, city, postalCode, country, appointmentDuration, medicId);
        return findById(medicId);
    }

    @Override
    public List<Schedule> getMedicSchedules(UUID medicId) {
        return jdbcTemplate.query(
                "SELECT * FROM schedules WHERE medic_id = ? ORDER BY weekday, start_time",
                (rs, rowNum) -> {
                    Schedule schedule = new Schedule();
                    schedule.setId(UUID.fromString(rs.getString("id")));
                    schedule.setMedicId(UUID.fromString(rs.getString("medic_id")));
                    schedule.setWeekday(java.time.DayOfWeek.valueOf(rs.getString("weekday")));
                    schedule.setStartTime(rs.getTime("start_time").toLocalTime());
                    schedule.setEndTime(rs.getTime("end_time").toLocalTime());
                    schedule.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    schedule.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                    return schedule;
                },
                medicId);
    }
}
