package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.model.dto.PatientRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class PatientJdbcDao implements PatientDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<PatientRow> ROW_MAPPER = (rs, rowNum) -> {
        PatientRow patientRow = new PatientRow();
        patientRow.setId(UUID.fromString(rs.getString("id")));
        patientRow.setUserId(UUID.fromString(rs.getString("user_id")));
        patientRow.setCoverageName(rs.getString("coverage_name"));
        patientRow.setCoveragePlan(rs.getString("coverage_plan"));
        patientRow.setAfiliateNumber(rs.getString("afiliate_number"));
        patientRow.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        patientRow.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return patientRow;
    };

    @Autowired
    public PatientJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("patients")
                .usingColumns("id", "user_id", "coverage_name", "coverage_plan", "afiliate_number");
    }

    @Override
    public PatientRow findById(final UUID id) {
        final List<PatientRow> list = jdbcTemplate.query("SELECT * FROM patients WHERE id = ?", ROW_MAPPER, id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public PatientRow findByUserId(final UUID userId) {
        final List<PatientRow> list = jdbcTemplate.query("SELECT * FROM patients WHERE user_id = ?", ROW_MAPPER,
                userId);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public PatientRow findByAfiliateNumber(final String afiliateNumber) {
        final List<PatientRow> list = jdbcTemplate.query("SELECT * FROM patients WHERE afiliate_number = ?", ROW_MAPPER,
                afiliateNumber);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<PatientRow> findByCoverageName(final String coverageName) {
        return jdbcTemplate.query("SELECT * FROM patients WHERE coverage_name = ?", ROW_MAPPER, coverageName);
    }

    @Override
    public List<PatientRow> findAll() {
        return jdbcTemplate.query("SELECT * FROM patients", ROW_MAPPER);
    }

    @Override
    public PatientRow create(final UUID userId, final String coverageName, final String coveragePlan,
            final String afiliateNumber) {
        final Map<String, Object> args = new HashMap<>();
        args.put("user_id", userId);
        args.put("coverage_name", coverageName);
        args.put("coverage_plan", coveragePlan);
        args.put("afiliate_number", afiliateNumber);

        final UUID patientId = UUID.randomUUID();
        args.put("id", patientId);

        jdbcInsert.execute(args);

        PatientRow patientRow = new PatientRow(userId, coverageName, coveragePlan, afiliateNumber);
        patientRow.setId(patientId);
        return patientRow;
    }

    @Override
    public PatientRow update(final PatientRow patientRow) {
        jdbcTemplate.update(
                "UPDATE patients SET coverage_name = ?, coverage_plan = ?, afiliate_number = ? WHERE id = ?",
                patientRow.getCoverageName(), patientRow.getCoveragePlan(), patientRow.getAfiliateNumber(),
                patientRow.getId());
        return patientRow;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM patients WHERE id = ?", id);
    }
}
