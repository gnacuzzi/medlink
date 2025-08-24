package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.ScheduleRow;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

public interface ScheduleDao {
    ScheduleRow findById(UUID id);

    List<ScheduleRow> findByMedicOfficeId(UUID medicOfficeId);

    List<ScheduleRow> findByWeekday(DayOfWeek weekday);

    List<ScheduleRow> findByMedicOfficeIdAndWeekday(UUID medicOfficeId, DayOfWeek weekday);

    List<ScheduleRow> findAll();

    ScheduleRow create(UUID medicOfficeId, DayOfWeek weekday, java.time.LocalTime startTime,
            java.time.LocalTime endTime);

    ScheduleRow update(ScheduleRow scheduleRow);

    void delete(UUID id);
}
