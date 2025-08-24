package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.dto.AppointmentRow;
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

    private final static RowMapper<AppointmentRow> ROW_MAPPER = (rs, rowNum) -> {
        AppointmentRow appointmentRow = new AppointmentRow();
        appointmentRow.setId(UUID.fromString(rs.getString("id")));
        appointmentRow.setMedicId(UUID.fromString(rs.getString("medic_id")));
        appointmentRow.setPatientId(UUID.fromString(rs.getString("patient_id")));
        if (rs.getString("office_location_id") != null) {
            appointmentRow.setOfficeLocationId(UUID.fromString(rs.getString("office_location_id")));
        }
        appointmentRow.setAppointmentAt(rs.getTimestamp("appointment_at").toLocalDateTime());
        appointmentRow.setReason(rs.getString("reason"));
        appointmentRow.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        appointmentRow.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return appointmentRow;
    };

    @Autowired
    public AppointmentJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("appointments")
                .usingColumns("id", "medic_id", "patient_id", "office_location_id", "appointment_at", "reason");
    }

    @Override
    public AppointmentRow findById(final UUID id) {
        final List<AppointmentRow> list = jdbcTemplate.query(
                "SELECT * FROM appointments WHERE id = ?",
                ROW_MAPPER,
                id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<AppointmentRow> findByMedic(final Medic medic) {
        return jdbcTemplate.query(
                "SELECT * FROM appointments WHERE medic_id = ? ORDER BY appointment_at",
                ROW_MAPPER,
                medic.getId().toString());
    }

    @Override
    public List<AppointmentRow> findByPatient(final Patient patient) {
        return jdbcTemplate.query(
                "SELECT * FROM appointments WHERE patient_id = ? ORDER BY appointment_at",
                ROW_MAPPER,
                patient.getId().toString());
    }

    @Override
    public List<AppointmentRow> findByDateRange(final LocalDateTime startDate, final LocalDateTime endDate) {
        return jdbcTemplate.query(
                "SELECT * FROM appointments WHERE appointment_at BETWEEN ? AND ? ORDER BY appointment_at",
                ROW_MAPPER,
                startDate, endDate);
    }

    @Override
    public List<AppointmentRow> findByMedicAndDateRange(final Medic medic, final LocalDateTime startDate,
            final LocalDateTime endDate) {
        return jdbcTemplate.query(
                "SELECT * FROM appointments WHERE medic_id = ? AND appointment_at BETWEEN ? AND ? ORDER BY appointment_at",
                ROW_MAPPER,
                medic.getId().toString(), startDate, endDate);
    }

    @Override
    public List<AppointmentRow> findAll() {
        return jdbcTemplate.query("SELECT * FROM appointments ORDER BY appointment_at", ROW_MAPPER);
    }

    @Override
    public AppointmentRow create(final Medic medic, final Patient patient, final LocalDateTime appointmentAt,
            final String reason) {
        final Map<String, Object> args = new HashMap<>();
        args.put("medic_id", medic.getId());
        args.put("patient_id", patient.getId());
        args.put("appointment_at", appointmentAt);
        args.put("reason", reason);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        AppointmentRow appointmentRow = new AppointmentRow(medic.getId(), patient.getId(), appointmentAt, reason);
        appointmentRow.setId(id);
        return appointmentRow;
    }

    @Override
    public AppointmentRow update(final AppointmentRow appointmentRow) {
        jdbcTemplate.update(
                "UPDATE appointments SET medic_id = ?, patient_id = ?, appointment_at = ?, reason = ? WHERE id = ?",
                appointmentRow.getMedicId(),
                appointmentRow.getPatientId(),
                appointmentRow.getAppointmentAt(),
                appointmentRow.getReason(),
                appointmentRow.getId());
        return appointmentRow;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM appointments WHERE id = ?", id);
    }
}
