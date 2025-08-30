package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientComplete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;

import java.sql.Types;
import java.time.LocalDate;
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

    // RowMapper to map SQL result set to PatientComplete object
    // ASK: Esto debería ir en otra clase? Igual después vamos a usar ORM asi que no lo veo muy relevante
    private final static RowMapper<PatientComplete> ROW_MAPPER = (rs, rowNum) -> {
        PatientComplete patient = new PatientComplete();
        patient.setId(UUID.fromString(rs.getString("patient_id")));
        patient.setCoverageName(rs.getString("coverage_name"));
        patient.setCoveragePlan(rs.getString("coverage_plan"));
        patient.setAffiliateNumber(rs.getString("affiliate_number"));
        patient.setCreatedAt(rs.getTimestamp("patient_created_at").toLocalDateTime());
        patient.setUpdatedAt(rs.getTimestamp("patient_updated_at").toLocalDateTime());
        
        patient.setIdNumber(rs.getString("id_number"));
        patient.setFirstName(rs.getString("first_name"));
        patient.setLastName(rs.getString("last_name"));
        patient.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        patient.setEmail(rs.getString("email"));
        patient.setMobile(rs.getString("mobile"));
        patient.setPasswordHash(rs.getString("password_hash"));
        
        return patient;
    };

    // Base SELECT query to fetch patient along with user details
    private static final String SELECT_QUERY = 
        "SELECT p.id as patient_id, p.coverage_name, p.coverage_plan, p.affiliate_number, " +
        "p.created_at as patient_created_at, p.updated_at as patient_updated_at, " +
        "u.id_number, u.first_name, u.last_name, u.date_of_birth, u.email, u.mobile, u.password_hash " +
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
    public PatientComplete findById(final UUID id) {
        final String query = SELECT_QUERY + " WHERE p.id = ?";
        final List<PatientComplete> list = jdbcTemplate.query(query, ROW_MAPPER, id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<PatientComplete> findAll(UUID userId, String affiliateNumber, String idNumber, String coverageName, String medicEmail) {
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
    
    // TODO: Chequear que lo de arriba anda bien, después eliminar esto
    // @Override
    // public PatientComplete findByUserId(final UUID userId) {
    //     final String query = SELECT_QUERY + " WHERE p.user_id = ?";
    //     final List<PatientComplete> list = jdbcTemplate.query(query, ROW_MAPPER, userId);
    //     if (list.isEmpty()) {
    //         return null;
    //     }
    //     return list.getFirst();
    // }


    // @Override
    // public PatientComplete findByAffiliateNumber(final String affiliateNumber) {
    //     final String query = SELECT_QUERY + " WHERE p.affiliate_number = ?";
    //     final List<PatientComplete> list = jdbcTemplate.query(query, ROW_MAPPER, affiliateNumber);
    //     if (list.isEmpty()) {
    //         return null;
    //     }
    //     return list.getFirst();
    // }

    // @Override
    // public PatientComplete findByIdNumber(final String idNumber) {
    //     final String query = SELECT_QUERY + " WHERE u.id_number = ?";
    //     final List<PatientComplete> list = jdbcTemplate.query(query, ROW_MAPPER, idNumber);
    //     if (list.isEmpty()) {
    //         return null;
    //     }
    //     return list.getFirst();
    // }

    // @Override
    // public List<PatientComplete> findByCoverageName(final String coverageName) {
    //     final String query = SELECT_QUERY + " WHERE p.coverage_name = ?";
    //     return jdbcTemplate.query(query, ROW_MAPPER, coverageName);
    // }

    // @Override
    // public List<PatientComplete> findAll() {
    //     return jdbcTemplate.query(SELECT_QUERY, ROW_MAPPER);
    // }

    // Hasta aca

    @Override
    public PatientComplete create(final Patient patient) {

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
    public PatientComplete update(final Patient patient) {
        jdbcTemplate.update(
                "UPDATE patients SET coverage_name = ?, coverage_plan = ?, affiliate_number = ?, updated_at = ? WHERE id = ?",
                patient.getCoverageName(), patient.getCoveragePlan(), patient.getAffiliateNumber(),
                LocalDateTime.now(), patient.getId());

        return findById(patient.getId());
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM patients WHERE id = ?", id);
    }
}
