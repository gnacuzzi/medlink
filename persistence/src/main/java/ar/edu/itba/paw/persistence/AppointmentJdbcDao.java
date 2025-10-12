package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

//@Repository
public class AppointmentJdbcDao implements AppointmentDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private static final String PATIENT_OWNERSHIP_QUERY =
            "SELECT EXISTS(" +
                    " SELECT 1" +
                    " FROM appointments a" +
                    " JOIN patients p ON a.patient_id = p.id" +
                    " JOIN users u ON p.user_id = u.id" +
                    " WHERE a.id = ? AND LOWER(u.email) = LOWER(?)" +
                    ")";

    private static final String MEDIC_OWNERSHIP_QUERY =
            "SELECT EXISTS(" +
                    " SELECT 1" +
                    " FROM appointments a" +
                    " JOIN medics m ON a.medic_id = m.id" +
                    " JOIN users u ON m.user_id = u.id" +
                    " WHERE a.id = ? AND LOWER(u.email) = LOWER(?)" +
                    ")";

    private static final String MEDIC_PATIENT_HISTORY_QUERY =
            "SELECT EXISTS(" +
                    " SELECT 1" +
                    " FROM appointments a" +
                    " JOIN medics m ON a.medic_id = m.id" +
                    " JOIN users u ON m.user_id = u.id" +
                    " WHERE a.patient_id = ? AND LOWER(u.email) = LOWER(?)" +
                    ")";

    // Base SELECT query to fetch appointment along with medic and patient details
    // (medics and patients also with user details)
    private static final String SELECT_QUERY = "SELECT " +
            "a.id as appointment_id, " +
            "a.appointment_at, " +
            "a.reason, " +
            "a.duration, " +
            "a.created_at as appointment_created_at, " +
            "a.updated_at as appointment_updated_at, " +
            "m.id as medic_id, " +
            "m.license_number, " +
            "m.specialty, " +
            "m.name as medic_name, " +
            "m.address as medic_address, " +
            "m.city as medic_city, " +
            "m.postal_code as medic_postal_code, " +
            "m.country as medic_country, " +
            "m.appointment_duration, " +
            "m.created_at as medic_created_at, " +
            "m.updated_at as medic_updated_at, " +
            "mu.id as medic_user_id, " +
            "mu.id_number as medic_id_number, " +
            "mu.first_name as medic_first_name, " +
            "mu.last_name as medic_last_name, " +
            "mu.date_of_birth as medic_date_of_birth, " +
            "mu.email as medic_email, " +
            "mu.mobile as medic_mobile, " +
            "mu.password_hash as medic_password_hash, " +
            "mu.locale as medic_locale, " +
            "mu.created_at as medic_user_created_at, " +
            "mu.updated_at as medic_user_updated_at, " +
            "p.id as patient_id, " +
            "p.coverage_name, " +
            "p.coverage_plan, " +
            "p.affiliate_number, " +
            "p.created_at as patient_created_at, " +
            "p.updated_at as patient_updated_at, " +
            "pu.id as patient_user_id, " +
            "pu.id_number as patient_id_number, " +
            "pu.first_name as patient_first_name, " +
            "pu.last_name as patient_last_name, " +
            "pu.date_of_birth as patient_date_of_birth, " +
            "pu.email as patient_email, " +
            "pu.mobile as patient_mobile, " +
            "pu.password_hash as patient_password_hash, " +
            "pu.locale as patient_locale, " +
            "pu.created_at as patient_user_created_at, " +
            "pu.updated_at as patient_user_updated_at " +
            "FROM appointments a " +
            "INNER JOIN medics m ON a.medic_id = m.id " +
            "INNER JOIN users mu ON m.user_id = mu.id " +
            "INNER JOIN patients p ON a.patient_id = p.id " +
            "INNER JOIN users pu ON p.user_id = pu.id";

    //@Autowired
    public AppointmentJdbcDao(final DataSource ds) {
        this.jdbcTemplate = new JdbcTemplate(ds);
        this.jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("appointments")
                .usingColumns("id", "medic_id", "patient_id", "appointment_at", "reason", "duration");
    }

    private final static RowMapper<Appointment> ROW_MAPPER = (rs, rowNum) -> {
        // Create Appointment
        Appointment appointment = new Appointment();
        appointment.setId(UUID.fromString(rs.getString("appointment_id")));
        appointment.setAppointmentAt(rs.getTimestamp("appointment_at").toLocalDateTime());
        appointment.setReason(rs.getString("reason"));
        appointment.setDuration(rs.getTime("duration") != null ? rs.getTime("duration").toLocalTime() : null);
        appointment.setCreatedAt(rs.getTimestamp("appointment_created_at").toLocalDateTime());
        appointment.setUpdatedAt(rs.getTimestamp("appointment_updated_at").toLocalDateTime());

        // Create Medic User
        User medicUser = new User();
        medicUser.setId(UUID.fromString(rs.getString("medic_user_id")));
        medicUser.setIdNumber(rs.getString("medic_id_number"));
        medicUser.setFirstName(rs.getString("medic_first_name"));
        medicUser.setLastName(rs.getString("medic_last_name"));
        medicUser.setDateOfBirth(rs.getDate("medic_date_of_birth").toLocalDate());
        medicUser.setEmail(rs.getString("medic_email"));
        medicUser.setMobile(rs.getString("medic_mobile"));
        medicUser.setPasswordHash(rs.getString("medic_password_hash"));
        medicUser.setLocale(rs.getString("medic_locale"));
        medicUser.setCreatedAt(rs.getTimestamp("medic_user_created_at").toLocalDateTime());
        medicUser.setUpdatedAt(rs.getTimestamp("medic_user_updated_at").toLocalDateTime());

        // Create Medic
        Medic medic = new Medic();
        medic.setId(UUID.fromString(rs.getString("medic_id")));
        medic.setLicenseNumber(rs.getString("license_number"));
        medic.setSpecialty(rs.getString("specialty"));
        medic.setName(rs.getString("medic_name"));
        medic.setAddress(rs.getString("medic_address"));
        medic.setCity(rs.getString("medic_city"));
        medic.setPostalCode(rs.getString("medic_postal_code"));
        medic.setCountry(rs.getString("medic_country"));
        medic.setAppointmentDuration(
                rs.getTime("appointment_duration") != null ? rs.getTime("appointment_duration").toLocalTime() : null);
        medic.setCreatedAt(rs.getTimestamp("medic_created_at").toLocalDateTime());
        medic.setUpdatedAt(rs.getTimestamp("medic_updated_at").toLocalDateTime());
        medic.setUser(medicUser);

        // Create Patient User
        User patientUser = new User();
        patientUser.setId(UUID.fromString(rs.getString("patient_user_id")));
        patientUser.setIdNumber(rs.getString("patient_id_number"));
        patientUser.setFirstName(rs.getString("patient_first_name"));
        patientUser.setLastName(rs.getString("patient_last_name"));
        patientUser.setDateOfBirth(rs.getDate("patient_date_of_birth").toLocalDate());
        patientUser.setEmail(rs.getString("patient_email"));
        patientUser.setMobile(rs.getString("patient_mobile"));
        patientUser.setPasswordHash(rs.getString("patient_password_hash"));
        patientUser.setLocale(rs.getString("patient_locale"));
        patientUser.setCreatedAt(rs.getTimestamp("patient_user_created_at").toLocalDateTime());
        patientUser.setUpdatedAt(rs.getTimestamp("patient_user_updated_at").toLocalDateTime());

        // Create Patient
        Patient patient = new Patient();
        patient.setId(UUID.fromString(rs.getString("patient_id")));
        patient.setCoverageName(rs.getString("coverage_name"));
        patient.setCoveragePlan(rs.getString("coverage_plan"));
        patient.setAffiliateNumber(rs.getString("affiliate_number"));
        patient.setCreatedAt(rs.getTimestamp("patient_created_at").toLocalDateTime());
        patient.setUpdatedAt(rs.getTimestamp("patient_updated_at").toLocalDateTime());
        patient.setUser(patientUser);

        // Set relationships
        appointment.setMedic(medic);
        appointment.setPatient(patient);

        return appointment;
    };

    private final static RowMapper<Medic> MEDIC_ROW_MAPPER = (rs, rowNum) -> {
        // Create Medic User
        User medicUser = new User();
        medicUser.setId(UUID.fromString(rs.getString("medic_user_id")));
        medicUser.setIdNumber(rs.getString("medic_id_number"));
        medicUser.setFirstName(rs.getString("medic_first_name"));
        medicUser.setLastName(rs.getString("medic_last_name"));
        medicUser.setDateOfBirth(rs.getDate("medic_date_of_birth").toLocalDate());
        medicUser.setEmail(rs.getString("medic_email"));
        medicUser.setMobile(rs.getString("medic_mobile"));
        medicUser.setPasswordHash(rs.getString("medic_password_hash"));
        medicUser.setLocale(rs.getString("medic_locale"));
        medicUser.setCreatedAt(rs.getTimestamp("medic_user_created_at").toLocalDateTime());
        medicUser.setUpdatedAt(rs.getTimestamp("medic_user_updated_at").toLocalDateTime());

        // Create Medic
        Medic medic = new Medic();
        medic.setId(UUID.fromString(rs.getString("medic_id")));
        medic.setLicenseNumber(rs.getString("license_number"));
        medic.setSpecialty(rs.getString("specialty"));
        medic.setName(rs.getString("medic_name"));
        medic.setAddress(rs.getString("medic_address"));
        medic.setCity(rs.getString("medic_city"));
        medic.setPostalCode(rs.getString("medic_postal_code"));
        medic.setCountry(rs.getString("medic_country"));
        medic.setAppointmentDuration(
                rs.getTime("appointment_duration") != null ? rs.getTime("appointment_duration").toLocalTime() : null);
        medic.setCreatedAt(rs.getTimestamp("medic_created_at").toLocalDateTime());
        medic.setUpdatedAt(rs.getTimestamp("medic_updated_at").toLocalDateTime());
        medic.setUser(medicUser);

        return medic;
    };

    private final static RowMapper<Patient> PATIENT_ROW_MAPPER = (rs, rowNum) -> {
        // Create Patient User
        User patientUser = new User();
        patientUser.setId(UUID.fromString(rs.getString("patient_user_id")));
        patientUser.setIdNumber(rs.getString("patient_id_number"));
        patientUser.setFirstName(rs.getString("patient_first_name"));
        patientUser.setLastName(rs.getString("patient_last_name"));
        patientUser.setDateOfBirth(rs.getDate("patient_date_of_birth").toLocalDate());
        patientUser.setEmail(rs.getString("patient_email"));
        patientUser.setMobile(rs.getString("patient_mobile"));
        patientUser.setPasswordHash(rs.getString("patient_password_hash"));
        patientUser.setLocale(rs.getString("patient_locale"));
        patientUser.setCreatedAt(rs.getTimestamp("patient_user_created_at").toLocalDateTime());
        patientUser.setUpdatedAt(rs.getTimestamp("patient_user_updated_at").toLocalDateTime());

        // Create Patient
        Patient patient = new Patient();
        patient.setId(UUID.fromString(rs.getString("patient_id")));
        patient.setCoverageName(rs.getString("coverage_name"));
        patient.setCoveragePlan(rs.getString("coverage_plan"));
        patient.setAffiliateNumber(rs.getString("affiliate_number"));
        patient.setCreatedAt(rs.getTimestamp("patient_created_at").toLocalDateTime());
        patient.setUpdatedAt(rs.getTimestamp("patient_updated_at").toLocalDateTime());
        patient.setUser(patientUser);

        return patient;
    };

    @Override
    public Appointment findById(UUID id) {
        return jdbcTemplate.queryForObject(SELECT_QUERY + " WHERE a.id = ?", ROW_MAPPER, id);
    }

    @Override
    public PaginatedResult<Appointment> findAll(UUID medicId, UUID patientId, LocalDateTime startDate,
            LocalDateTime endDate, boolean isDescending, int page, int pageSize) {
        StringBuilder queryBuilder = new StringBuilder(SELECT_QUERY + " WHERE 1=1");
        StringBuilder countQueryBuilder = new StringBuilder("SELECT COUNT(*) FROM appointments a WHERE 1=1");
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();

        if (medicId != null) {
            queryBuilder.append(" AND a.medic_id = ?");
            countQueryBuilder.append(" AND a.medic_id = ?");
            params.add(medicId);
            types.add(Types.OTHER); // UUID type
        }

        if (patientId != null) {
            queryBuilder.append(" AND a.patient_id = ?");
            countQueryBuilder.append(" AND a.patient_id = ?");
            params.add(patientId);
            types.add(Types.OTHER); // UUID type
        }

        if (startDate != null) {
            queryBuilder.append(" AND a.appointment_at >= ?");
            countQueryBuilder.append(" AND a.appointment_at >= ?");
            params.add(startDate);
            types.add(Types.TIMESTAMP);
        }

        if (endDate != null) {
            queryBuilder.append(" AND a.appointment_at <= ?");
            countQueryBuilder.append(" AND a.appointment_at <= ?");
            params.add(endDate);
            types.add(Types.TIMESTAMP);
        }

        Integer totalItemsResult = jdbcTemplate.queryForObject(countQueryBuilder.toString(), params.toArray(),
                types.stream().mapToInt(i -> i).toArray(), Integer.class);
        int totalItems = (totalItemsResult != null) ? totalItemsResult : 0;

        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        int offset = (page - 1) * pageSize;

        String paginatedQuery = queryBuilder.toString() +
                " ORDER BY a.appointment_at " + (isDescending ? "DESC" : "ASC") + " LIMIT ? OFFSET ?";

        params.add(pageSize);
        params.add(offset);
        types.add(Types.INTEGER);
        types.add(Types.INTEGER);

        List<Appointment> appointments = jdbcTemplate.query(paginatedQuery, params.toArray(),
                types.stream().mapToInt(i -> i).toArray(), ROW_MAPPER);

        return new PaginatedResult<>(appointments, totalItems, pageSize, page, totalPages);
    }

    @Override
    public PaginatedResult<Medic> findMedicsByPatient(UUID patientId, String specialty, String licenseNumber, int page, int pageSize) {
        // Base query to get distinct medics from appointments for a specific patient
        String baseQuery = "SELECT DISTINCT " +
                "m.id as medic_id, " +
                "m.license_number, " +
                "m.specialty, " +
                "m.name as medic_name, " +
                "m.address as medic_address, " +
                "m.city as medic_city, " +
                "m.postal_code as medic_postal_code, " +
                "m.country as medic_country, " +
                "m.appointment_duration, " +
                "m.created_at as medic_created_at, " +
                "m.updated_at as medic_updated_at, " +
                "mu.id as medic_user_id, " +
                "mu.id_number as medic_id_number, " +
                "mu.first_name as medic_first_name, " +
                "mu.last_name as medic_last_name, " +
                "mu.date_of_birth as medic_date_of_birth, " +
                "mu.email as medic_email, " +
                "mu.mobile as medic_mobile, " +
                "mu.password_hash as medic_password_hash, " +
                "mu.locale as medic_locale, " +
                "mu.created_at as medic_user_created_at, " +
                "mu.updated_at as medic_user_updated_at " +
                "FROM appointments a " +
                "INNER JOIN medics m ON a.medic_id = m.id " +
                "INNER JOIN users mu ON m.user_id = mu.id " +
                "WHERE a.patient_id = ?";

        StringBuilder queryBuilder = new StringBuilder(baseQuery);
        StringBuilder countQueryBuilder = new StringBuilder(
                "SELECT COUNT(DISTINCT m.id) FROM appointments a " +
                "INNER JOIN medics m ON a.medic_id = m.id " +
                "WHERE a.patient_id = ?");
        
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();
        
        // Add patientId parameter
        params.add(patientId);
        types.add(Types.OTHER);

        // Add specialty filter if provided
        if (specialty != null && !specialty.trim().isEmpty()) {
            queryBuilder.append(" AND LOWER(m.specialty) LIKE LOWER(?)");
            countQueryBuilder.append(" AND LOWER(m.specialty) LIKE LOWER(?)");
            params.add("%" + specialty.trim() + "%");
            types.add(Types.VARCHAR);
        }

        // Add license number filter if provided
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            queryBuilder.append(" AND m.license_number LIKE ?");
            countQueryBuilder.append(" AND m.license_number LIKE ?");
            params.add("%" + licenseNumber.trim() + "%");
            types.add(Types.VARCHAR);
        }

        // Get total count
        Integer totalItemsResult = jdbcTemplate.queryForObject(countQueryBuilder.toString(), 
                params.toArray(), types.stream().mapToInt(i -> i).toArray(), Integer.class);
        int totalItems = (totalItemsResult != null) ? totalItemsResult : 0;

        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        int offset = (page - 1) * pageSize;

        // Add ordering and pagination
        String paginatedQuery = queryBuilder.toString() +
                " ORDER BY mu.last_name ASC, mu.first_name ASC LIMIT ? OFFSET ?";

        params.add(pageSize);
        params.add(offset);
        types.add(Types.INTEGER);
        types.add(Types.INTEGER);

        List<Medic> medics = jdbcTemplate.query(paginatedQuery, params.toArray(),
                types.stream().mapToInt(i -> i).toArray(), MEDIC_ROW_MAPPER);

        return new PaginatedResult<>(medics, totalItems, pageSize, page, totalPages);
    }

    @Override
    public PaginatedResult<Patient> findPatientsByMedic(UUID medicId, String affiliateNumber, String idNumber, String coverageName, String medicEmail, int page, int pageSize) {
        // Base query to get distinct patients from appointments for a specific medic
        String baseQuery = "SELECT DISTINCT " +
                "p.id as patient_id, " +
                "p.coverage_name, " +
                "p.coverage_plan, " +
                "p.affiliate_number, " +
                "p.created_at as patient_created_at, " +
                "p.updated_at as patient_updated_at, " +
                "pu.id as patient_user_id, " +
                "pu.id_number as patient_id_number, " +
                "pu.first_name as patient_first_name, " +
                "pu.last_name as patient_last_name, " +
                "pu.date_of_birth as patient_date_of_birth, " +
                "pu.email as patient_email, " +
                "pu.mobile as patient_mobile, " +
                "pu.password_hash as patient_password_hash, " +
                "pu.locale as patient_locale, " +
                "pu.created_at as patient_user_created_at, " +
                "pu.updated_at as patient_user_updated_at " +
                "FROM appointments a " +
                "INNER JOIN patients p ON a.patient_id = p.id " +
                "INNER JOIN users pu ON p.user_id = pu.id " +
                "WHERE a.medic_id = ?";

        StringBuilder queryBuilder = new StringBuilder(baseQuery);
        StringBuilder countQueryBuilder = new StringBuilder(
                "SELECT COUNT(DISTINCT p.id) FROM appointments a " +
                "INNER JOIN patients p ON a.patient_id = p.id " +
                "INNER JOIN users pu ON p.user_id = pu.id " +
                "WHERE a.medic_id = ?");
        
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();
        
        // Add medicId parameter
        params.add(medicId);
        types.add(Types.OTHER);

        // Add affiliate number filter if provided
        if (affiliateNumber != null && !affiliateNumber.trim().isEmpty()) {
            queryBuilder.append(" AND p.affiliate_number LIKE ?");
            countQueryBuilder.append(" AND p.affiliate_number LIKE ?");
            params.add("%" + affiliateNumber.trim() + "%");
            types.add(Types.VARCHAR);
        }

        // Add ID number filter if provided
        if (idNumber != null && !idNumber.trim().isEmpty()) {
            queryBuilder.append(" AND pu.id_number LIKE ?");
            countQueryBuilder.append(" AND pu.id_number LIKE ?");
            params.add("%" + idNumber.trim() + "%");
            types.add(Types.VARCHAR);
        }

        // Add coverage name filter if provided
        if (coverageName != null && !coverageName.trim().isEmpty()) {
            queryBuilder.append(" AND LOWER(p.coverage_name) LIKE LOWER(?)" );
            countQueryBuilder.append(" AND LOWER(p.coverage_name) LIKE LOWER(?)");
            params.add("%" + coverageName.trim() + "%");
            types.add(Types.VARCHAR);
        }

        // Add medic email filter if provided (this filters patients by their medic's email)
        if (medicEmail != null && !medicEmail.trim().isEmpty()) {
            queryBuilder.append(" AND EXISTS (SELECT 1 FROM medics m2 INNER JOIN users mu2 ON m2.user_id = mu2.id WHERE m2.id = a.medic_id AND LOWER(mu2.email) LIKE LOWER(?))");
            countQueryBuilder.append(" AND EXISTS (SELECT 1 FROM medics m2 INNER JOIN users mu2 ON m2.user_id = mu2.id WHERE m2.id = a.medic_id AND LOWER(mu2.email) LIKE LOWER(?))");
            params.add("%" + medicEmail.trim() + "%");
            types.add(Types.VARCHAR);
        }

        // Get total count
        Integer totalItemsResult = jdbcTemplate.queryForObject(countQueryBuilder.toString(), 
                params.toArray(), types.stream().mapToInt(i -> i).toArray(), Integer.class);
        int totalItems = (totalItemsResult != null) ? totalItemsResult : 0;

        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        int offset = (page - 1) * pageSize;

        // Add ordering and pagination
        String paginatedQuery = queryBuilder.toString() +
                " ORDER BY pu.last_name ASC, pu.first_name ASC LIMIT ? OFFSET ?";

        params.add(pageSize);
        params.add(offset);
        types.add(Types.INTEGER);
        types.add(Types.INTEGER);

        List<Patient> patients = jdbcTemplate.query(paginatedQuery, params.toArray(),
                types.stream().mapToInt(i -> i).toArray(), PATIENT_ROW_MAPPER);

        return new PaginatedResult<>(patients, totalItems, pageSize, page, totalPages);
    }

    @Override
    public Appointment create(UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason) {
        // Get medic's appointment duration
        String durationQuery = "SELECT appointment_duration FROM medics WHERE id = ?";
        java.sql.Time durationTime = jdbcTemplate.queryForObject(durationQuery, java.sql.Time.class, medicId);

        final Map<String, Object> args = new HashMap<>();
        args.put("medic_id", medicId);
        args.put("patient_id", patientId);
        args.put("appointment_at", appointmentAt);
        args.put("reason", reason);
        args.put("duration", durationTime);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        return findById(id);
    }

    @Override
    public Appointment update(Appointment appointment) {
        jdbcTemplate.update(
                "UPDATE appointments SET medic_id = ?, patient_id = ?, appointment_at = ?, reason = ?, duration = ? WHERE id = ?",
                appointment.getMedic().getId(), appointment.getPatient().getId(), appointment.getAppointmentAt(),
                appointment.getReason(), appointment.getDuration(), appointment.getId());
        return findById(appointment.getId());
    }

    @Override
    public void delete(UUID id) {
        jdbcTemplate.update("DELETE FROM appointments WHERE id = ?", id);
    }

    @Override
    public boolean isOwnedByPatientUsername(UUID appointmentId, String username) {
        if (appointmentId == null || username == null) {
            return false;
        }
        Boolean owned = jdbcTemplate.queryForObject(PATIENT_OWNERSHIP_QUERY, Boolean.class, appointmentId, username);
        return Boolean.TRUE.equals(owned);
    }

    @Override
    public boolean isOwnedByMedicUsername(UUID appointmentId, String username) {
        if (appointmentId == null || username == null) {
            return false;
        }
        Boolean owned = jdbcTemplate.queryForObject(MEDIC_OWNERSHIP_QUERY, Boolean.class, appointmentId, username);
        return Boolean.TRUE.equals(owned);
    }

    @Override
    public long countPendingAppointmentsByMedic(UUID medicId) {
        if (medicId == null) {
            return 0;
        }
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM appointments WHERE medic_id = ? AND appointment_at > NOW()",
                Long.class, medicId);
        return count != null ? count : 0;
    }

    @Override
    public long countPendingAppointmentsByPatient(UUID patientId) {
        if (patientId == null) {
            return 0;
        }
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM appointments WHERE patient_id = ? AND appointment_at > NOW()",
                Long.class, patientId);
        return count != null ? count : 0;
    }

    @Override
    public long countUniqueMedicsByPatient(UUID patientId) {
        if (patientId == null) {
            return 0;
        }
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT medic_id) FROM appointments WHERE patient_id = ?",
                Long.class, patientId);
        return count != null ? count : 0;
    }

    @Override
    public long countUniquePatientsByMedic(UUID medicId) {
        if (medicId == null) {
            return 0;
        }
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT patient_id) FROM appointments WHERE medic_id = ?",
                Long.class, medicId);
        return count != null ? count : 0;
    }

    @Override
    public boolean hasAppointmentBetweenMedicAndPatient(UUID patientId, String medicUsername) {
        if (patientId == null || medicUsername == null) {
            return false;
        }
        Boolean exists = jdbcTemplate.queryForObject(MEDIC_PATIENT_HISTORY_QUERY, Boolean.class, patientId, medicUsername);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean hasConflictingAppointment(UUID medicId, LocalDateTime appointmentAt, UUID excludeAppointmentId) {
        StringBuilder query = new StringBuilder(
                "SELECT COUNT(*) FROM appointments WHERE medic_id = ? AND appointment_at = ?");

        List<Object> params = new ArrayList<>();
        params.add(medicId);
        params.add(appointmentAt);

        if (excludeAppointmentId != null) {
            query.append(" AND id != ?");
            params.add(excludeAppointmentId);
        }

        Integer count = jdbcTemplate.queryForObject(query.toString(), Integer.class, params.toArray());
        return count != null && count > 0;
    }
}
