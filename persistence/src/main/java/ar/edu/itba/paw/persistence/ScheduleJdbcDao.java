package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ScheduleDao;
import ar.edu.itba.paw.model.Schedule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class ScheduleJdbcDao implements ScheduleDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;

    @Autowired
    public ScheduleJdbcDao(final DataSource ds) {
        this.jdbcTemplate = new JdbcTemplate();
        this.jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("schedules")
                .usingGeneratedKeyColumns("id")
                .usingColumns("medic_id", "weekday", "start_time", "end_time");
    }

    private final static RowMapper<Schedule> ROW_MAPPER = (rs, rowNum) -> {
        Schedule schedule = new Schedule();
        schedule.setId(UUID.fromString(rs.getString("id")));
        schedule.setMedicId(UUID.fromString(rs.getString("medic_id")));
        schedule.setWeekday(DayOfWeek.valueOf(rs.getString("weekday")));
        schedule.setStartTime(rs.getTime("start_time").toLocalTime());
        schedule.setEndTime(rs.getTime("end_time").toLocalTime());
        schedule.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        schedule.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return schedule;
    };

    @Override
    public Schedule findById(UUID id) {
        return jdbcTemplate.queryForObject("SELECT * FROM schedules WHERE id = ?", ROW_MAPPER, id);
    }

    @Override
    public List<Schedule> findByMedicId(UUID medicId) {
        return jdbcTemplate.query("SELECT * FROM schedules WHERE medic_id = ? ORDER BY weekday, start_time", 
                                 ROW_MAPPER, medicId);
    }

    @Override
    public List<Schedule> findByMedicIdAndWeekday(UUID medicId, DayOfWeek weekday) {
        return jdbcTemplate.query("SELECT * FROM schedules WHERE medic_id = ? AND weekday = ? ORDER BY start_time", 
                                 ROW_MAPPER, medicId, weekday.name());
    }

    @Override
    public Schedule create(UUID medicId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        final Map<String, Object> args = new HashMap<>();
        args.put("medic_id", medicId);
        args.put("weekday", weekday.name());
        args.put("start_time", startTime);
        args.put("end_time", endTime);

        UUID id = UUID.randomUUID();
        args.put("id", id);

        return findById(id);
    }

    @Override
    public Schedule update(Schedule schedule) {
        jdbcTemplate.update("UPDATE schedules SET weekday = ?, start_time = ?, end_time = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                schedule.getWeekday().name(), schedule.getStartTime(), schedule.getEndTime(), schedule.getId());
        return findById(schedule.getId());
    }

    @Override
    public void delete(UUID id) {
        jdbcTemplate.update("DELETE FROM schedules WHERE id = ?", id);
    }

    @Override
    public void deleteByMedicId(UUID medicId) {
        jdbcTemplate.update("DELETE FROM schedules WHERE medic_id = ?", medicId);
    }

    @Override
    public boolean hasTimeConflict(UUID medicId, DayOfWeek weekday, LocalTime startTime, 
                                  LocalTime endTime, UUID excludeScheduleId) {
        StringBuilder query = new StringBuilder(
            "SELECT COUNT(*) FROM schedules WHERE medic_id = ? AND weekday = ? " +
            "AND ((start_time < ? AND end_time > ?) OR (start_time < ? AND end_time > ?) " +
            "OR (start_time >= ? AND end_time <= ?))"
        );
        
        Object[] params = {medicId, weekday.name(), endTime, startTime, startTime, startTime, startTime, endTime};
        
        if (excludeScheduleId != null) {
            query.append(" AND id != ?");
            Object[] newParams = new Object[params.length + 1];
            System.arraycopy(params, 0, newParams, 0, params.length);
            newParams[params.length] = excludeScheduleId;
            params = newParams;
        }
        
        Integer count = jdbcTemplate.queryForObject(query.toString(), params, Integer.class);
        return count != null && count > 0;
    }

    @Override
    public boolean isMedicAvailableAt(UUID medicId, DayOfWeek weekday, LocalTime time) {
        String query = "SELECT COUNT(*) FROM schedules WHERE medic_id = ? AND weekday = ? AND start_time <= ? AND end_time > ?";
        Integer count = jdbcTemplate.queryForObject(query, 
            new Object[]{medicId, weekday.name(), time, time}, 
            Integer.class);
        return count != null && count > 0;
    }
}
