package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ExamLinkDao;
import ar.edu.itba.paw.model.dto.ExamLinkRow;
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
public class ExamLinkJdbcDao implements ExamLinkDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<ExamLinkRow> ROW_MAPPER = (rs, rowNum) -> {
        ExamLinkRow examLinkRow = new ExamLinkRow();
        examLinkRow.setId(UUID.fromString(rs.getString("id")));
        examLinkRow.setExamId(UUID.fromString(rs.getString("exam_id")));
        examLinkRow.setLink(rs.getString("link"));
        examLinkRow.setExpiresAt(rs.getTimestamp("expires_at").toLocalDateTime());
        examLinkRow.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        examLinkRow.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return examLinkRow;
    };

    @Autowired
    public ExamLinkJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("exam_links")
                .usingColumns("id", "exam_id", "link", "expires_at");
    }

    @Override
    public ExamLinkRow findById(final UUID id) {
        final List<ExamLinkRow> list = jdbcTemplate.query("SELECT * FROM exam_links WHERE id = ?", ROW_MAPPER, id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public ExamLinkRow findByLink(final String link) {
        final List<ExamLinkRow> list = jdbcTemplate.query("SELECT * FROM exam_links WHERE link = ?", ROW_MAPPER, link);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<ExamLinkRow> findByExamId(final UUID examId) {
        return jdbcTemplate.query("SELECT * FROM exam_links WHERE exam_id = ? ORDER BY created_at", ROW_MAPPER, examId);
    }

    @Override
    public List<ExamLinkRow> findByExpiresAtBefore(final LocalDateTime dateTime) {
        return jdbcTemplate.query("SELECT * FROM exam_links WHERE expires_at < ? ORDER BY expires_at", ROW_MAPPER,
                dateTime);
    }

    @Override
    public List<ExamLinkRow> findAll() {
        return jdbcTemplate.query("SELECT * FROM exam_links ORDER BY created_at", ROW_MAPPER);
    }

    @Override
    public ExamLinkRow create(final UUID examId, final String link, final LocalDateTime expiresAt) {
        final Map<String, Object> args = new HashMap<>();
        args.put("exam_id", examId);
        args.put("link", link);
        args.put("expires_at", expiresAt);

        final UUID examLinkId = UUID.randomUUID();
        args.put("id", examLinkId);

        jdbcInsert.execute(args);

        ExamLinkRow examLinkRow = new ExamLinkRow(examId, link, expiresAt);
        examLinkRow.setId(examLinkId);
        return examLinkRow;
    }

    @Override
    public ExamLinkRow update(final ExamLinkRow examLinkRow) {
        jdbcTemplate.update(
                "UPDATE exam_links SET exam_id = ?, link = ?, expires_at = ? WHERE id = ?",
                examLinkRow.getExamId(), examLinkRow.getLink(), examLinkRow.getExpiresAt(), examLinkRow.getId());
        return examLinkRow;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM exam_links WHERE id = ?", id);
    }
}
