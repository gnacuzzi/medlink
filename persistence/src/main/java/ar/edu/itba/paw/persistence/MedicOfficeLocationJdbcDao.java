package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicOfficeLocationDao;
import ar.edu.itba.paw.model.MedicOfficeLocation;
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
public class MedicOfficeLocationJdbcDao implements MedicOfficeLocationDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    private final static RowMapper<MedicOfficeLocation> ROW_MAPPER = (rs, rowNum) -> {
        MedicOfficeLocation location = new MedicOfficeLocation();
        location.setId(UUID.fromString(rs.getString("id")));
        location.setName(rs.getString("name"));
        location.setAddress(rs.getString("address"));
        location.setCity(rs.getString("city"));
        location.setPostalCode(rs.getString("postal_code"));
        location.setCountry(rs.getString("country"));
        location.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        location.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return location;
    };

    @Autowired
    public MedicOfficeLocationJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("medic_office_locations")
                .usingColumns("id", "name", "address", "city", "postal_code", "country");
    }

    @Override
    public MedicOfficeLocation findById(final UUID id) {
        final List<MedicOfficeLocation> list = jdbcTemplate.query(
                "SELECT * FROM medic_office_locations WHERE id = ?",
                ROW_MAPPER,
                id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<MedicOfficeLocation> findByCity(final String city) {
        return jdbcTemplate.query(
                "SELECT * FROM medic_office_locations WHERE city = ?",
                ROW_MAPPER,
                city);
    }

    @Override
    public List<MedicOfficeLocation> findByCountry(final String country) {
        return jdbcTemplate.query(
                "SELECT * FROM medic_office_locations WHERE country = ?",
                ROW_MAPPER,
                country);
    }

    @Override
    public List<MedicOfficeLocation> findAll() {
        return jdbcTemplate.query("SELECT * FROM medic_office_locations", ROW_MAPPER);
    }

    @Override
    public MedicOfficeLocation create(final String name, final String address, final String city,
            final String postalCode, final String country) {
        final Map<String, Object> args = new HashMap<>();
        args.put("name", name);
        args.put("address", address);
        args.put("city", city);
        args.put("postal_code", postalCode);
        args.put("country", country);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);

        MedicOfficeLocation location = new MedicOfficeLocation(name, address, city, postalCode, country);
        location.setId(id);
        return location;
    }

    @Override
    public MedicOfficeLocation update(final MedicOfficeLocation location) {
        jdbcTemplate.update(
                "UPDATE medic_office_locations SET name = ?, address = ?, city = ?, postal_code = ?, country = ? WHERE id = ?",
                location.getName(),
                location.getAddress(),
                location.getCity(),
                location.getPostalCode(),
                location.getCountry(),
                location.getId());
        return location;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM medic_office_locations WHERE id = ?", id);
    }
}
