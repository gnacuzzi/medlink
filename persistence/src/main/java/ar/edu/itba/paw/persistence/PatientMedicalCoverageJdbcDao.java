package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PatientMedicalCoverageDao;
import ar.edu.itba.paw.model.PatientMedicalCoverage;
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
public class PatientMedicalCoverageJdbcDao implements PatientMedicalCoverageDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<PatientMedicalCoverage> ROW_MAPPER = (rs, rowNum) -> {
        PatientMedicalCoverage coverage = new PatientMedicalCoverage();
        coverage.setId(UUID.fromString(rs.getString("id")));
        coverage.setName(rs.getString("name"));
        coverage.setPlan(rs.getString("plan"));
        coverage.setAfiliateNumber(rs.getString("afiliate_number"));
        coverage.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        coverage.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return coverage;
    };

    @Autowired
    public PatientMedicalCoverageJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("patient_medical_coverage")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public PatientMedicalCoverage findById(final UUID id) {
        final List<PatientMedicalCoverage> list = jdbcTemplate.query(
                "SELECT * FROM patient_medical_coverage WHERE id = ?",
                ROW_MAPPER,
                id.toString());
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public PatientMedicalCoverage findByAfiliateNumber(final String afiliateNumber) {
        final List<PatientMedicalCoverage> list = jdbcTemplate.query(
                "SELECT * FROM patient_medical_coverage WHERE afiliate_number = ?",
                ROW_MAPPER,
                afiliateNumber);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<PatientMedicalCoverage> findAll() {
        return jdbcTemplate.query("SELECT * FROM patient_medical_coverage", ROW_MAPPER);
    }

    @Override
    public PatientMedicalCoverage create(final String name, final String plan, final String afiliateNumber) {
        final Map<String, Object> args = new HashMap<>();
        args.put("name", name);
        args.put("plan", plan);
        args.put("afiliate_number", afiliateNumber);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        PatientMedicalCoverage coverage = new PatientMedicalCoverage(name, plan, afiliateNumber);
        coverage.setId(id);
        return coverage;
    }

    @Override
    public PatientMedicalCoverage update(final PatientMedicalCoverage coverage) {
        jdbcTemplate.update(
                "UPDATE patient_medical_coverage SET name = ?, plan = ?, afiliate_number = ? WHERE id = ?",
                coverage.getName(),
                coverage.getPlan(),
                coverage.getAfiliateNumber(),
                coverage.getId().toString());
        return coverage;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM patient_medical_coverage WHERE id = ?", id.toString());
    }
}
