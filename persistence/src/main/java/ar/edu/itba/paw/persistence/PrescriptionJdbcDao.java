package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PrescriptionDao;
import ar.edu.itba.paw.model.Prescription;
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
public class PrescriptionJdbcDao implements PrescriptionDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<Prescription> ROW_MAPPER = (rs, rowNum) -> {
        Prescription prescription = new Prescription();
        prescription.setId(UUID.fromString(rs.getString("id")));
        // Note: appointment would need to be loaded separately
        prescription.setFrequency(rs.getString("frequency"));
        prescription.setDescription(rs.getString("description"));
        prescription.setPrescriptionFile(rs.getBytes("prescription_file"));
        prescription.setBought(rs.getBoolean("is_bought"));
        prescription.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        prescription.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return prescription;
    };

    @Autowired
    public PrescriptionJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("prescriptions")
                .usingColumns("id", "appointment_id", "frequency", "description", "prescription_file", "is_bought");
    }

    @Override
    public Prescription findById(final UUID id) {
        final List<Prescription> list = jdbcTemplate.query(
                "SELECT * FROM prescriptions WHERE id = ?",
                ROW_MAPPER,
                id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<Prescription> findByAppointment(final Appointment appointment) {
        return jdbcTemplate.query(
                "SELECT * FROM prescriptions WHERE appointment_id = ? ORDER BY created_at",
                ROW_MAPPER,
                appointment.getId().toString());
    }

    @Override
    public List<Prescription> findByIsBought(final boolean isBought) {
        return jdbcTemplate.query(
                "SELECT * FROM prescriptions WHERE is_bought = ? ORDER BY created_at",
                ROW_MAPPER,
                isBought);
    }

    @Override
    public List<Prescription> findAll() {
        return jdbcTemplate.query("SELECT * FROM prescriptions ORDER BY created_at", ROW_MAPPER);
    }

    @Override
    public Prescription create(final Appointment appointment, final String frequency, final String description,
            final byte[] prescriptionFile) {
        final Map<String, Object> args = new HashMap<>();
        args.put("appointment_id", appointment.getId());
        args.put("frequency", frequency);
        args.put("description", description);
        args.put("prescription_file", prescriptionFile);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        Prescription prescription = new Prescription(appointment, frequency, description, prescriptionFile);
        prescription.setId(id);
        return prescription;
    }

    @Override
    public Prescription update(final Prescription prescription) {
        jdbcTemplate.update(
                "UPDATE prescriptions SET appointment_id = ?, frequency = ?, description = ?, prescription_file = ?, is_bought = ? WHERE id = ?",
                prescription.getAppointment().getId(),
                prescription.getFrequency(),
                prescription.getDescription(),
                prescription.getPrescriptionFile(),
                prescription.isBought(),
                prescription.getId());
        return prescription;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM prescriptions WHERE id = ?", id);
    }
}
