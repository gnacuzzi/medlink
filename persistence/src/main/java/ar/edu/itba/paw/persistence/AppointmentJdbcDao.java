package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.User;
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
public class AppointmentJdbcDao implements AppointmentDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<Appointment> ROW_MAPPER = (rs, rowNum) -> {
        Appointment appointment = new Appointment();
        appointment.setId(UUID.fromString(rs.getString("id")));
        // Note: medic, patient, and officeLocation would need to be loaded separately
        // or through joins if you want to implement eager loading
        appointment.setAppointmentAt(rs.getTimestamp("appointment_at").toLocalDateTime());
        appointment.setReason(rs.getString("reason"));
        appointment.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        appointment.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return appointment;
    };

    @Autowired
    public AppointmentJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("appointments")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Appointment findById(final UUID id) {
        final List<Appointment> list = jdbcTemplate.query(
                "SELECT * FROM appointments WHERE id = ?",
                ROW_MAPPER,
                id.toString());
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<Appointment> findByMedic(final User medic) {
        return jdbcTemplate.query(
                "SELECT * FROM appointments WHERE medic_id = ? ORDER BY appointment_at",
                ROW_MAPPER,
                medic.getId().toString());
    }

    @Override
    public List<Appointment> findByPatient(final User patient) {
        return jdbcTemplate.query(
                "SELECT * FROM appointments WHERE patient_id = ? ORDER BY appointment_at",
                ROW_MAPPER,
                patient.getId().toString());
    }

    @Override
    public List<Appointment> findByDateRange(final LocalDateTime startDate, final LocalDateTime endDate) {
        return jdbcTemplate.query(
                "SELECT * FROM appointments WHERE appointment_at BETWEEN ? AND ? ORDER BY appointment_at",
                ROW_MAPPER,
                startDate, endDate);
    }

    @Override
    public List<Appointment> findByMedicAndDateRange(final User medic, final LocalDateTime startDate,
            final LocalDateTime endDate) {
        return jdbcTemplate.query(
                "SELECT * FROM appointments WHERE medic_id = ? AND appointment_at BETWEEN ? AND ? ORDER BY appointment_at",
                ROW_MAPPER,
                medic.getId().toString(), startDate, endDate);
    }

    @Override
    public List<Appointment> findAll() {
        return jdbcTemplate.query("SELECT * FROM appointments ORDER BY appointment_at", ROW_MAPPER);
    }

    @Override
    public Appointment create(final User medic, final User patient, final LocalDateTime appointmentAt,
            final String reason) {
        final Map<String, Object> args = new HashMap<>();
        args.put("medic_id", medic.getId().toString());
        args.put("patient_id", patient.getId().toString());
        args.put("appointment_at", appointmentAt);
        args.put("reason", reason);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        Appointment appointment = new Appointment(medic, patient, appointmentAt, reason);
        appointment.setId(id);
        return appointment;
    }

    @Override
    public Appointment update(final Appointment appointment) {
        jdbcTemplate.update(
                "UPDATE appointments SET medic_id = ?, patient_id = ?, appointment_at = ?, reason = ? WHERE id = ?",
                appointment.getMedic().getId().toString(),
                appointment.getPatient().getId().toString(),
                appointment.getAppointmentAt(),
                appointment.getReason(),
                appointment.getId().toString());
        return appointment;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM appointments WHERE id = ?", id.toString());
    }
}
