package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicInfoDao;
import ar.edu.itba.paw.model.MedicInfo;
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
public class MedicInfoJdbcDao implements MedicInfoDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<MedicInfo> ROW_MAPPER = (rs, rowNum) -> {
        MedicInfo medicInfo = new MedicInfo();
        medicInfo.setId(UUID.fromString(rs.getString("id")));
        medicInfo.setLicenseNumber(rs.getString("license_number"));
        medicInfo.setSpecialty(rs.getString("specialty"));
        medicInfo.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        medicInfo.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return medicInfo;
    };

    @Autowired
    public MedicInfoJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("medic_info")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public MedicInfo findById(final UUID id) {
        final List<MedicInfo> list = jdbcTemplate.query(
                "SELECT * FROM medic_info WHERE id = ?",
                ROW_MAPPER,
                id.toString());
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public MedicInfo findByLicenseNumber(final String licenseNumber) {
        final List<MedicInfo> list = jdbcTemplate.query(
                "SELECT * FROM medic_info WHERE license_number = ?",
                ROW_MAPPER,
                licenseNumber);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<MedicInfo> findBySpecialty(final String specialty) {
        return jdbcTemplate.query(
                "SELECT * FROM medic_info WHERE specialty = ?",
                ROW_MAPPER,
                specialty);
    }

    @Override
    public List<MedicInfo> findAll() {
        return jdbcTemplate.query("SELECT * FROM medic_info", ROW_MAPPER);
    }

    @Override
    public MedicInfo create(final String licenseNumber, final String specialty) {
        final Map<String, Object> args = new HashMap<>();
        args.put("license_number", licenseNumber);
        args.put("specialty", specialty);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        MedicInfo medicInfo = new MedicInfo(licenseNumber, specialty);
        medicInfo.setId(id);
        return medicInfo;
    }

    @Override
    public MedicInfo update(final MedicInfo medicInfo) {
        jdbcTemplate.update(
                "UPDATE medic_info SET license_number = ?, specialty = ? WHERE id = ?",
                medicInfo.getLicenseNumber(),
                medicInfo.getSpecialty(),
                medicInfo.getId().toString());
        return medicInfo;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM medic_info WHERE id = ?", id.toString());
    }
}
