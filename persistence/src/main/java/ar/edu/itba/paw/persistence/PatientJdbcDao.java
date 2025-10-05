package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.PaginatedResult;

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

@Repository
public class PatientJdbcDao implements PatientDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert patientJdbcInsert;

    private final static RowMapper<Patient> ROW_MAPPER = (rs, rowNum) -> {
        Patient patient = new Patient();
        patient.setId(UUID.fromString(rs.getString("patient_id")));
        patient.setCoverageName(rs.getString("coverage_name"));
        patient.setCoveragePlan(rs.getString("coverage_plan"));
        patient.setAffiliateNumber(rs.getString("affiliate_number"));
        patient.setCreatedAt(rs.getTimestamp("patient_created_at").toLocalDateTime());
        patient.setUpdatedAt(rs.getTimestamp("patient_updated_at").toLocalDateTime());

        patient.setUser(new User(rs.getString("id_number"), rs.getString("first_name"), rs.getString("last_name"),
                rs.getDate("date_of_birth").toLocalDate(), rs.getString("email"), rs.getString("mobile"),
                rs.getString("password_hash"), rs.getString("locale")));
        patient.getUser().setId(rs.getObject("user_id", java.util.UUID.class));
        patient.getUser().setCreatedAt(rs.getTimestamp("user_created_at").toLocalDateTime());
        patient.getUser().setUpdatedAt(rs.getTimestamp("user_updated_at").toLocalDateTime());

        return patient;
    };

    private static final String SELECT_QUERY = "SELECT p.id as patient_id, p.user_id as user_id, p.coverage_name, p.coverage_plan, p.affiliate_number, "
            +
            "p.created_at as patient_created_at, p.updated_at as patient_updated_at, " +
            "u.id_number, u.first_name, u.last_name, u.date_of_birth, u.email, u.mobile, u.password_hash, u.locale, " +
            "u.created_at as user_created_at, u.updated_at as user_updated_at " +
            "FROM patients p " +
            "INNER JOIN users u ON p.user_id = u.id";

    @Autowired
    public PatientJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        patientJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("patients")
                .usingColumns("id", "user_id", "coverage_name", "coverage_plan", "affiliate_number");
    }

    @Override
    public Patient findByUserId(final UUID userId) {
        final String query = SELECT_QUERY + " WHERE p.user_id = ?";
        final List<Patient> list = jdbcTemplate.query(query, ROW_MAPPER, userId);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public Patient findById(final UUID id) {
        final String query = SELECT_QUERY + " WHERE p.id = ?";
        final List<Patient> list = jdbcTemplate.query(query, ROW_MAPPER, id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public Patient findByEmail(String email) {
        final String query = SELECT_QUERY + " WHERE u.email = ?";
        final List<Patient> list = jdbcTemplate.query(query, ROW_MAPPER, email);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<Patient> findAll(UUID userId, String affiliateNumber, String idNumber, String coverageName,
            String medicEmail) {
        StringBuilder queryBuilder = new StringBuilder(SELECT_QUERY);
        boolean hasConditions = false;
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();

        if (userId != null) {
            queryBuilder.append(" WHERE p.user_id = ?");
            params.add(userId);
            types.add(Types.OTHER);
            hasConditions = true;
        }
        if (affiliateNumber != null) {
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" p.affiliate_number = ?");
            params.add(affiliateNumber);
            types.add(Types.VARCHAR);
            hasConditions = true;
        }
        if (idNumber != null) {
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" u.id_number = ?");
            params.add(idNumber);
            types.add(Types.VARCHAR);
            hasConditions = true;
        }
        if (coverageName != null) {
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" p.coverage_name = ?");
            params.add(coverageName);
            types.add(Types.VARCHAR);
        }
        // TODO: Filtro por medicEmail

        final String query = queryBuilder.toString();
        return jdbcTemplate.query(query, params.toArray(), types.stream().mapToInt(i -> i).toArray(), ROW_MAPPER);
    }

    @Override
    public PaginatedResult<Patient> findAllPaginated(UUID userId, String affiliateNumber, String idNumber,
            String coverageName, String medicEmail, int page, int pageSize) {

        StringBuilder baseQueryBuilder = new StringBuilder(SELECT_QUERY);
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();

        boolean hasConditions = addFiltersToQuery(baseQueryBuilder, params, types, userId, affiliateNumber,
                idNumber, coverageName, medicEmail);

        String countQuery = "SELECT COUNT(*) FROM patients p INNER JOIN users u ON p.user_id = u.id";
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
                " ORDER BY p.created_at DESC LIMIT ? OFFSET ?";

        params.add(pageSize);
        params.add(offset);
        types.add(Types.INTEGER);
        types.add(Types.INTEGER);

        List<Patient> patients = jdbcTemplate.query(paginatedQuery, params.toArray(),
                types.stream().mapToInt(i -> i).toArray(), ROW_MAPPER);

        return new PaginatedResult<>(patients, totalItems, pageSize, page, totalPages);
    }

    private boolean addFiltersToQuery(StringBuilder queryBuilder, List<Object> params, List<Integer> types,
            UUID userId, String affiliateNumber, String idNumber, String coverageName, String medicEmail) {
        boolean hasConditions = false;

        if (userId != null) {
            queryBuilder.append(" WHERE p.user_id = ?");
            params.add(userId);
            types.add(Types.OTHER);
            hasConditions = true;
        }
        if (affiliateNumber != null) {
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" p.affiliate_number = ?");
            params.add(affiliateNumber);
            types.add(Types.VARCHAR);
            hasConditions = true;
        }
        if (idNumber != null) {
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" u.id_number = ?");
            params.add(idNumber);
            types.add(Types.VARCHAR);
            hasConditions = true;
        }
        if (coverageName != null) {
            String coverageNameNormalized = '%' + coverageName.toLowerCase() + '%';
            queryBuilder.append(hasConditions ? " AND" : " WHERE").append(" p.coverage_name ilike ?");
            params.add(coverageNameNormalized);
            types.add(Types.VARCHAR);
            hasConditions = true;
        }
        // TODO: Filtro por medicEmail

        return hasConditions;
    }

    @Override
    public Patient create(final Patient patient) {

        final UUID patientId = UUID.randomUUID();
        final Map<String, Object> patientArgs = new HashMap<>();
        patientArgs.put("id", patientId);
        patientArgs.put("user_id", patient.getUser().getId());
        patientArgs.put("coverage_name", patient.getCoverageName());
        patientArgs.put("coverage_plan", patient.getCoveragePlan());
        patientArgs.put("affiliate_number", patient.getAffiliateNumber());
        patientArgs.put("created_at", LocalDateTime.now());
        patientArgs.put("updated_at", LocalDateTime.now());

        patientJdbcInsert.execute(patientArgs);

        return findById(patientId);
    }

    @Override
    public Patient update(final Patient patient) {
        jdbcTemplate.update(
                "UPDATE patients SET coverage_name = ?, coverage_plan = ?, affiliate_number = ? WHERE id = ?",
                patient.getCoverageName(), patient.getCoveragePlan(), patient.getAffiliateNumber(),
                patient.getId());

        return findById(patient.getId());
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM patients WHERE id = ?", id);
    }
}
