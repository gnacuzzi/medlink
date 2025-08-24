package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PreviousExamDao;
import ar.edu.itba.paw.model.dto.PreviousExamRow;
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
public class PreviousExamJdbcDao implements PreviousExamDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<PreviousExamRow> ROW_MAPPER = (rs, rowNum) -> {
        PreviousExamRow previousExamRow = new PreviousExamRow();
        previousExamRow.setId(UUID.fromString(rs.getString("id")));
        previousExamRow.setPatientId(UUID.fromString(rs.getString("patient_id")));
        previousExamRow.setType(rs.getString("type"));
        previousExamRow.setDescription(rs.getString("description"));
        previousExamRow.setFile(rs.getBytes("file"));
        previousExamRow.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        previousExamRow.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return previousExamRow;
    };

    @Autowired
    public PreviousExamJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("previous_exams")
                .usingColumns("id", "patient_id", "type", "description", "file");
    }

    @Override
    public PreviousExamRow findById(final UUID id) {
        final List<PreviousExamRow> list = jdbcTemplate.query("SELECT * FROM previous_exams WHERE id = ?", ROW_MAPPER,
                id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<PreviousExamRow> findByPatientId(final UUID patientId) {
        return jdbcTemplate.query("SELECT * FROM previous_exams WHERE patient_id = ? ORDER BY created_at", ROW_MAPPER,
                patientId);
    }

    @Override
    public List<PreviousExamRow> findByType(final String type) {
        return jdbcTemplate.query("SELECT * FROM previous_exams WHERE type = ? ORDER BY created_at", ROW_MAPPER, type);
    }

    @Override
    public List<PreviousExamRow> findAll() {
        return jdbcTemplate.query("SELECT * FROM previous_exams ORDER BY created_at", ROW_MAPPER);
    }

    @Override
    public PreviousExamRow create(final UUID patientId, final String type, final String description,
            final byte[] file) {
        final Map<String, Object> args = new HashMap<>();
        args.put("patient_id", patientId);
        args.put("type", type);
        args.put("description", description);
        args.put("file", file);

        final UUID previousExamId = UUID.randomUUID();
        args.put("id", previousExamId);

        jdbcInsert.execute(args);

        PreviousExamRow previousExamRow = new PreviousExamRow(patientId, type, description, file);
        previousExamRow.setId(previousExamId);
        return previousExamRow;
    }

    @Override
    public PreviousExamRow update(final PreviousExamRow previousExamRow) {
        jdbcTemplate.update(
                "UPDATE previous_exams SET patient_id = ?, type = ?, description = ?, file = ? WHERE id = ?",
                previousExamRow.getPatientId(), previousExamRow.getType(), previousExamRow.getDescription(),
                previousExamRow.getFile(), previousExamRow.getId());
        return previousExamRow;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM previous_exams WHERE id = ?", id);
    }
}
