package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class AppointmentJdbcDao implements AppointmentDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    @Autowired
    public AppointmentJdbcDao(final JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("appointments")
                .usingGeneratedKeyColumns("id")
                .usingColumns("medic_id", "patient_id", "appointment_at", "reason");
    }

    private final static RowMapper<Appointment> ROW_MAPPER = (rs, rowNum) -> {
        Appointment appointment = new Appointment();
        appointment.setId(UUID.fromString(rs.getString("id")));

        //todo: chequear que esto este bien
        Medic medic = new Medic();
        medic.setId(UUID.fromString(rs.getString("medic_id")));
        appointment.setMedic(medic);
        
        Patient patient = new Patient();
        patient.setId(UUID.fromString(rs.getString("patient_id")));
        appointment.setPatient(patient);
        
        appointment.setAppointmentAt(rs.getTimestamp("appointment_at").toLocalDateTime());
        appointment.setReason(rs.getString("reason"));
        appointment.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        appointment.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return appointment;
    };

    @Override
    public Appointment findById(UUID id) {
        return jdbcTemplate.queryForObject("SELECT * FROM appointments WHERE id = ?", ROW_MAPPER, id);
    }

    @Override
    public PaginatedResult<Appointment> findAll(Medic medic, Patient patient, LocalDateTime startDate, LocalDateTime endDate, int page, int pageSize) {
        StringBuilder queryBuilder = new StringBuilder("SELECT * FROM appointments WHERE 1=1");
        List<Object> params = new ArrayList<>();
        List<Integer> types = new ArrayList<>();
        
        if (medic != null && medic.getId() != null) {
            queryBuilder.append(" AND medic_id = ?");
            params.add(medic.getId());
            types.add(Types.OTHER); // UUID type
        }
        
        if (patient != null && patient.getId() != null) {
            queryBuilder.append(" AND patient_id = ?");
            params.add(patient.getId());
            types.add(Types.OTHER); // UUID type
        }
        
        if (startDate != null) {
            queryBuilder.append(" AND appointment_at >= ?");
            params.add(startDate);
            types.add(Types.TIMESTAMP);
        }
        
        if (endDate != null) {
            queryBuilder.append(" AND appointment_at <= ?");
            params.add(endDate);
            types.add(Types.TIMESTAMP);
        }
        
        String countQuery = queryBuilder.toString().replace("SELECT *", "SELECT COUNT(*)");
        Integer totalItemsResult = jdbcTemplate.queryForObject(countQuery, params.toArray(), 
                types.stream().mapToInt(i -> i).toArray(), Integer.class);
        int totalItems = (totalItemsResult != null) ? totalItemsResult : 0;
        
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        int offset = (page - 1) * pageSize;
        
        String paginatedQuery = queryBuilder.toString() +
                " ORDER BY appointment_at ASC LIMIT ? OFFSET ?";
        
        params.add(pageSize);
        params.add(offset);
        types.add(Types.INTEGER);
        types.add(Types.INTEGER);
        
        List<Appointment> appointments = jdbcTemplate.query(paginatedQuery, params.toArray(),
                types.stream().mapToInt(i -> i).toArray(), ROW_MAPPER);
        
        return new PaginatedResult<>(appointments, totalItems, pageSize, page, totalPages);
    }

    @Override
    public Appointment create(Medic medic, Patient patient, LocalDateTime appointmentAt, String reason) {
        final Map<String, Object> args = new HashMap<>();
        args.put("medic_id", medic.getId());
        args.put("patient_id", patient.getId());
        args.put("appointment_at", appointmentAt);
        args.put("reason", reason);

        final UUID id = UUID.randomUUID();
        args.put("id", id);

        return findById(id);
    }

    @Override
    public Appointment update(Appointment appointment) {
        jdbcTemplate.update("UPDATE appointments SET medic_id = ?, patient_id = ?, appointment_at = ?, reason = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                appointment.getMedic().getId(), appointment.getPatient().getId(), appointment.getAppointmentAt(), appointment.getReason(), appointment.getId());
        return findById(appointment.getId());
    }

    @Override
    public void delete(UUID id) {
        jdbcTemplate.update("DELETE FROM appointments WHERE id = ?", id);
    }

    @Override
    public boolean hasConflictingAppointment(UUID medicId, LocalDateTime appointmentAt, UUID excludeAppointmentId) {
        StringBuilder query = new StringBuilder(
            "SELECT COUNT(*) FROM appointments WHERE medic_id = ? AND appointment_at = ?"
        );
        
        List<Object> params = new ArrayList<>();
        params.add(medicId);
        params.add(appointmentAt);
        
        if (excludeAppointmentId != null) {
            query.append(" AND id != ?");
            params.add(excludeAppointmentId);
        }
        
        Integer count = jdbcTemplate.queryForObject(query.toString(), params.toArray(), Integer.class);
        return count != null && count > 0;
    }
}
