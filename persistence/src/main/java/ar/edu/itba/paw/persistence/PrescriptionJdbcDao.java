package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PrescriptionDao;
import ar.edu.itba.paw.model.dto.PrescriptionRow;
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
public class PrescriptionJdbcDao implements PrescriptionDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<PrescriptionRow> ROW_MAPPER = (rs, rowNum) -> {
        PrescriptionRow prescriptionRow = new PrescriptionRow();
        prescriptionRow.setId(UUID.fromString(rs.getString("id")));
        prescriptionRow.setPatientId(UUID.fromString(rs.getString("patient_id")));
        prescriptionRow.setMedicId(UUID.fromString(rs.getString("medic_id")));

        String appointmentIdStr = rs.getString("appointment_id");
        if (appointmentIdStr != null) {
            prescriptionRow.setAppointmentId(UUID.fromString(appointmentIdStr));
        } else {
            prescriptionRow.setAppointmentId(null);
        }

        prescriptionRow.setFrequency(rs.getString("frequency"));
        prescriptionRow.setDescription(rs.getString("description"));
        prescriptionRow.setPrescriptionFile(rs.getBytes("prescription_file"));
        prescriptionRow.setBought(rs.getBoolean("is_bought"));
        prescriptionRow.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        prescriptionRow.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return prescriptionRow;
    };

    @Autowired
    public PrescriptionJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("prescriptions")
                .usingColumns("id", "patient_id", "medic_id", "appointment_id", "frequency", "description",
                        "prescription_file", "is_bought");
    }

    @Override
    public PrescriptionRow findById(final UUID id) {
        final List<PrescriptionRow> list = jdbcTemplate.query(
                "SELECT * FROM prescriptions WHERE id = ?",
                ROW_MAPPER,
                id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<PrescriptionRow> findByAppointment(final Appointment appointment) {
        return jdbcTemplate.query(
                "SELECT * FROM prescriptions WHERE appointment_id = ? ORDER BY created_at",
                ROW_MAPPER,
                appointment.getId().toString());
    }

    @Override
    public List<PrescriptionRow> findByIsBought(final boolean isBought) {
        return jdbcTemplate.query(
                "SELECT * FROM prescriptions WHERE is_bought = ? ORDER BY created_at",
                ROW_MAPPER,
                isBought);
    }

    @Override
    public List<PrescriptionRow> findAll() {
        return jdbcTemplate.query("SELECT * FROM prescriptions ORDER BY created_at", ROW_MAPPER);
    }

    @Override
    public PrescriptionRow create(final Appointment appointment, final String frequency, final String description,
            final byte[] prescriptionFile) {
        final Map<String, Object> args = new HashMap<>();
        args.put("patient_id", appointment.getPatient().getId());
        args.put("medic_id", appointment.getMedic().getId());
        args.put("appointment_id", appointment.getId());
        args.put("frequency", frequency);
        args.put("description", description);
        args.put("prescription_file", prescriptionFile);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        PrescriptionRow prescriptionRow = new PrescriptionRow(appointment.getPatient().getId(),
                appointment.getMedic().getId(),
                appointment.getId(), frequency, description, prescriptionFile);
        prescriptionRow.setId(id);
        return prescriptionRow;
    }

    @Override
    public PrescriptionRow update(final PrescriptionRow prescriptionRow) {
        jdbcTemplate.update(
                "UPDATE prescriptions SET patient_id = ?, medic_id = ?, appointment_id = ?, frequency = ?, description = ?, prescription_file = ?, is_bought = ? WHERE id = ?",
                prescriptionRow.getPatientId(),
                prescriptionRow.getMedicId(),
                prescriptionRow.getAppointmentId(),
                prescriptionRow.getFrequency(),
                prescriptionRow.getDescription(),
                prescriptionRow.getPrescriptionFile(),
                prescriptionRow.isBought(),
                prescriptionRow.getId());
        return prescriptionRow;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM prescriptions WHERE id = ?", id);
    }
}
