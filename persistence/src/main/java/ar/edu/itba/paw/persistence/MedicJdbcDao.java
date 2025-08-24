package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.model.dto.MedicRow;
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
public class MedicJdbcDao implements MedicDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<MedicRow> ROW_MAPPER = (rs, rowNum) -> {
        MedicRow medicRow = new MedicRow();
        medicRow.setId(UUID.fromString(rs.getString("id")));
        medicRow.setUserId(UUID.fromString(rs.getString("user_id")));
        medicRow.setLicenseNumber(rs.getString("license_number"));
        medicRow.setSpecialty(rs.getString("specialty"));
        medicRow.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        medicRow.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return medicRow;
    };

    @Autowired
    public MedicJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("medics")
                .usingColumns("id", "user_id", "license_number", "specialty");
    }

    @Override
    public MedicRow findById(final UUID id) {
        final List<MedicRow> list = jdbcTemplate.query("SELECT * FROM medics WHERE id = ?", ROW_MAPPER, id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public MedicRow findByUserId(final UUID userId) {
        final List<MedicRow> list = jdbcTemplate.query("SELECT * FROM medics WHERE user_id = ?", ROW_MAPPER, userId);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public MedicRow findByLicenseNumber(final String licenseNumber) {
        final List<MedicRow> list = jdbcTemplate.query("SELECT * FROM medics WHERE license_number = ?", ROW_MAPPER,
                licenseNumber);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<MedicRow> findBySpecialty(final String specialty) {
        return jdbcTemplate.query("SELECT * FROM medics WHERE specialty = ?", ROW_MAPPER, specialty);
    }

    @Override
    public List<MedicRow> findAll() {
        return jdbcTemplate.query("SELECT * FROM medics", ROW_MAPPER);
    }

    @Override
    public MedicRow create(final UUID userId, final String licenseNumber, final String specialty) {
        final Map<String, Object> args = new HashMap<>();
        args.put("user_id", userId);
        args.put("license_number", licenseNumber);
        args.put("specialty", specialty);

        final UUID medicId = UUID.randomUUID();
        args.put("id", medicId);

        jdbcInsert.execute(args);

        MedicRow medicRow = new MedicRow(userId, licenseNumber, specialty);
        medicRow.setId(medicId);
        return medicRow;
    }

    @Override
    public MedicRow update(final MedicRow medicRow) {
        jdbcTemplate.update("UPDATE medics SET license_number = ?, specialty = ? WHERE id = ?",
                medicRow.getLicenseNumber(), medicRow.getSpecialty(), medicRow.getId());
        return medicRow;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM medics WHERE id = ?", id);
    }
}
