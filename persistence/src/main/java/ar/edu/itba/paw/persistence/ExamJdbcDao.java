package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.model.dto.ExamRow;
import ar.edu.itba.paw.model.Appointment;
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
public class ExamJdbcDao implements ExamDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<ExamRow> ROW_MAPPER = (rs, rowNum) -> {
        ExamRow examRow = new ExamRow();
        examRow.setId(UUID.fromString(rs.getString("id")));

        String appointmentIdStr = rs.getString("appointment_id");
        if (appointmentIdStr != null) {
            examRow.setAppointmentId(UUID.fromString(appointmentIdStr));
        } else {
            examRow.setAppointmentId(null);
        }

        examRow.setPatientId(UUID.fromString(rs.getString("patient_id")));
        examRow.setMedicId(UUID.fromString(rs.getString("medic_id")));
        examRow.setDescription(rs.getString("description"));
        examRow.setType(rs.getString("type"));
        examRow.setOrderFile(rs.getBytes("order_file"));
        examRow.setResultFile(rs.getBytes("result_file"));
        examRow.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        examRow.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return examRow;
    };

    @Autowired
    public ExamJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("exams")
                .usingColumns("id", "appointment_id", "patient_id", "medic_id", "description", "type", "order_file",
                        "result_file");
    }

    @Override
    public ExamRow findById(final UUID id) {
        final List<ExamRow> list = jdbcTemplate.query(
                "SELECT * FROM exams WHERE id = ?",
                ROW_MAPPER,
                id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<ExamRow> findByAppointment(final Appointment appointment) {
        return jdbcTemplate.query(
                "SELECT * FROM exams WHERE appointment_id = ? ORDER BY created_at",
                ROW_MAPPER,
                appointment.getId().toString());
    }

    @Override
    public List<ExamRow> findAll() {
        return jdbcTemplate.query("SELECT * FROM exams ORDER BY created_at", ROW_MAPPER);
    }

    @Override
    public ExamRow create(final Appointment appointment, final String description, final String type,
            final byte[] orderFile) {
        if (appointment == null) {
            throw new IllegalArgumentException("Use createWithoutAppointment for exams without appointment");
        }
        
        final Map<String, Object> args = new HashMap<>();
        args.put("appointment_id", appointment.getId());
        args.put("patient_id", appointment.getPatient().getId());
        args.put("medic_id", appointment.getMedic().getId());
        args.put("description", description);
        args.put("type", type);
        args.put("order_file", orderFile);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        ExamRow examRow = new ExamRow(appointment.getId(), appointment.getPatient().getId(),
                appointment.getMedic().getId(),
                description, type, orderFile);
        examRow.setId(id);
        return examRow;
    }
    
    @Override
    public ExamRow createWithoutAppointment(final UUID patientId, final UUID medicId, final String description, 
            final String type, final byte[] orderFile) {
        final Map<String, Object> args = new HashMap<>();
        args.put("appointment_id", null);
        args.put("patient_id", patientId);
        args.put("medic_id", medicId);
        args.put("description", description);
        args.put("type", type);
        args.put("order_file", orderFile);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        ExamRow examRow = new ExamRow(null, patientId, medicId, description, type, orderFile);
        examRow.setId(id);
        return examRow;
    }
    
    @Override
    public List<ExamRow> findByPatientId(final UUID patientId) {
        return jdbcTemplate.query(
                "SELECT * FROM exams WHERE patient_id = ? ORDER BY created_at",
                ROW_MAPPER,
                patientId);
    }

    @Override
    public ExamRow update(final ExamRow examRow) {
        jdbcTemplate.update(
                "UPDATE exams SET appointment_id = ?, patient_id = ?, medic_id = ?, description = ?, type = ?, order_file = ?, result_file = ? WHERE id = ?",
                examRow.getAppointmentId(),
                examRow.getPatientId(),
                examRow.getMedicId(),
                examRow.getDescription(),
                examRow.getType(),
                examRow.getOrderFile(),
                examRow.getResultFile(),
                examRow.getId());
        return examRow;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM exams WHERE id = ?", id);
    }
}
