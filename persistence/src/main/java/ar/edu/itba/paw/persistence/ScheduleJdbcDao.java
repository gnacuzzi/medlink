package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ScheduleDao;
import ar.edu.itba.paw.model.dto.ScheduleRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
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

    private final static RowMapper<ScheduleRow> ROW_MAPPER = (rs, rowNum) -> {
        ScheduleRow scheduleRow = new ScheduleRow();
        scheduleRow.setId(UUID.fromString(rs.getString("id")));
        scheduleRow.setMedicOfficeId(UUID.fromString(rs.getString("medic_office_id")));
        scheduleRow.setWeekday(parseWeekday(rs.getString("weekday")));
        scheduleRow.setStartTime(rs.getTime("start_time").toLocalTime());
        scheduleRow.setEndTime(rs.getTime("end_time").toLocalTime());
        scheduleRow.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        scheduleRow.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return scheduleRow;
    };

    @Autowired
    public ScheduleJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("schedules")
                .usingColumns("id", "medic_office_id", "weekday", "start_time", "end_time");
    }

    @Override
    public ScheduleRow findById(final UUID id) {
        final List<ScheduleRow> list = jdbcTemplate.query("SELECT * FROM schedules WHERE id = ?", ROW_MAPPER, id);
        if (list.isEmpty()) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<ScheduleRow> findByMedicOfficeId(final UUID medicOfficeId) {
        return jdbcTemplate.query("SELECT * FROM schedules WHERE medic_office_id = ? ORDER BY weekday, start_time",
                ROW_MAPPER, medicOfficeId);
    }

    @Override
    public List<ScheduleRow> findByWeekday(final DayOfWeek weekday) {
        return jdbcTemplate.query("SELECT * FROM schedules WHERE weekday = ? ORDER BY start_time",
                ROW_MAPPER, weekday);
    }

    @Override
    public List<ScheduleRow> findByMedicOfficeIdAndWeekday(final UUID medicOfficeId, final DayOfWeek weekday) {
        return jdbcTemplate.query(
                "SELECT * FROM schedules WHERE medic_office_id = ? AND weekday = ? ORDER BY start_time",
                ROW_MAPPER, medicOfficeId, weekday);
    }

    @Override
    public List<ScheduleRow> findAll() {
        return jdbcTemplate.query("SELECT * FROM schedules ORDER BY medic_office_id, weekday, start_time", ROW_MAPPER);
    }

    @Override
    public ScheduleRow create(final UUID medicOfficeId, final DayOfWeek weekday, final LocalTime startTime,
            final LocalTime endTime) {
        final Map<String, Object> args = new HashMap<>();
        args.put("medic_office_id", medicOfficeId);
        args.put("weekday", weekday.name());
        args.put("start_time", startTime);
        args.put("end_time", endTime);

        final UUID scheduleId = UUID.randomUUID();
        args.put("id", scheduleId);

        jdbcInsert.execute(args);

        ScheduleRow scheduleRow = new ScheduleRow(medicOfficeId, weekday, startTime, endTime);
        scheduleRow.setId(scheduleId);
        return scheduleRow;
    }

    @Override
    public ScheduleRow update(final ScheduleRow scheduleRow) {
        jdbcTemplate.update(
                "UPDATE schedules SET medic_office_id = ?, weekday = ?, start_time = ?, end_time = ? WHERE id = ?",
                scheduleRow.getMedicOfficeId(), scheduleRow.getWeekday().name(), scheduleRow.getStartTime(),
                scheduleRow.getEndTime(), scheduleRow.getId());
        return scheduleRow;
    }

    @Override
    public void delete(final UUID id) {
        jdbcTemplate.update("DELETE FROM schedules WHERE id = ?", id);
    }

    /**
     * Parse weekday string from database to Java DayOfWeek enum
     * Database stores: 'MONDAY', 'TUESDAY', etc.
     * Java enum expects: 'MONDAY', 'TUESDAY', etc.
     */
    private static DayOfWeek parseWeekday(String weekdayStr) {
        if (weekdayStr == null) {
            throw new IllegalArgumentException("Weekday cannot be null");
        }

        try {
            return DayOfWeek.valueOf(weekdayStr);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid weekday value: " + weekdayStr +
                    ". Expected format: MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY");
        }
    }
}
