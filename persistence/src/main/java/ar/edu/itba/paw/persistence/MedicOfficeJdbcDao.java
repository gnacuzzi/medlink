package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicOfficeDao;
import ar.edu.itba.paw.model.dto.MedicOfficeRow;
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
public class MedicOfficeJdbcDao implements MedicOfficeDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<MedicOfficeRow> ROW_MAPPER = (rs, rowNum) -> {
        MedicOfficeRow medicOfficeRow = new MedicOfficeRow();
        medicOfficeRow.setId(UUID.fromString(rs.getString("id")));
        medicOfficeRow.setMedicId(UUID.fromString(rs.getString("medic_id")));
        medicOfficeRow.setOfficeLocationId(UUID.fromString(rs.getString("office_location_id")));
        return medicOfficeRow;
    };

    @Autowired
    public MedicOfficeJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("medics_offices")
                .usingColumns("id", "medic_id", "office_location_id");
    }

    @Override
    public MedicOfficeRow findById(final UUID id) {
        final List<MedicOfficeRow> list = jdbcTemplate.query("SELECT * FROM medics_offices WHERE id = ?", ROW_MAPPER, id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<MedicOfficeRow> findByMedicId(final UUID medicId) {
        return jdbcTemplate.query("SELECT * FROM medics_offices WHERE medic_id = ?", ROW_MAPPER, medicId);
    }

    @Override
    public List<MedicOfficeRow> findByOfficeLocationId(final UUID officeLocationId) {
        return jdbcTemplate.query("SELECT * FROM medics_offices WHERE office_location_id = ?", ROW_MAPPER, officeLocationId);
    }

    @Override
    public List<MedicOfficeRow> findAll() {
        return jdbcTemplate.query("SELECT * FROM medics_offices", ROW_MAPPER);
    }

    @Override
    public MedicOfficeRow create(final UUID medicId, final UUID officeLocationId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("medic_id", medicId);
        args.put("office_location_id", officeLocationId);

        final UUID medicOfficeId = UUID.randomUUID();
        args.put("id", medicOfficeId);

        jdbcInsert.execute(args);

        MedicOfficeRow medicOfficeRow = new MedicOfficeRow(medicId, officeLocationId);
        medicOfficeRow.setId(medicOfficeId);
        return medicOfficeRow;
    }

    @Override
    public MedicOfficeRow update(final MedicOfficeRow medicOfficeRow) {
        jdbcTemplate.update(
                "UPDATE medics_offices SET medic_id = ?, office_location_id = ? WHERE id = ?",
                medicOfficeRow.getMedicId(), medicOfficeRow.getOfficeLocationId(), medicOfficeRow.getId());
        return medicOfficeRow;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM medics_offices WHERE id = ?", id);
    }
}
