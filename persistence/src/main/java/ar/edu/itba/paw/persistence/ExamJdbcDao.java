package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Appointment;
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
public class ExamJdbcDao implements ExamDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<Exam> ROW_MAPPER = (rs, rowNum) -> {
        Exam exam = new Exam();
        exam.setId(UUID.fromString(rs.getString("id")));
        // Note: appointment would need to be loaded separately
        exam.setDescription(rs.getString("description"));
        exam.setOrderFile(rs.getBytes("order_file"));
        exam.setResultFile(rs.getBytes("result_file"));
        exam.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        exam.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return exam;
    };

    @Autowired
    public ExamJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("exams")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Exam findById(final UUID id) {
        final List<Exam> list = jdbcTemplate.query(
                "SELECT * FROM exams WHERE id = ?",
                ROW_MAPPER,
                id.toString());
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<Exam> findByAppointment(final Appointment appointment) {
        return jdbcTemplate.query(
                "SELECT * FROM exams WHERE appointment_id = ? ORDER BY created_at",
                ROW_MAPPER,
                appointment.getId().toString());
    }

    @Override
    public List<Exam> findAll() {
        return jdbcTemplate.query("SELECT * FROM exams ORDER BY created_at", ROW_MAPPER);
    }

    @Override
    public Exam create(final Appointment appointment, final String description, final byte[] orderFile) {
        final Map<String, Object> args = new HashMap<>();
        args.put("appointment_id", appointment.getId().toString());
        args.put("description", description);
        args.put("order_file", orderFile);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        Exam exam = new Exam(appointment, description, orderFile);
        exam.setId(id);
        return exam;
    }

    @Override
    public Exam update(final Exam exam) {
        jdbcTemplate.update(
                "UPDATE exams SET appointment_id = ?, description = ?, order_file = ?, result_file = ? WHERE id = ?",
                exam.getAppointment().getId().toString(),
                exam.getDescription(),
                exam.getOrderFile(),
                exam.getResultFile(),
                exam.getId().toString());
        return exam;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM exams WHERE id = ?", id.toString());
    }
}
