package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Schedule;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

public interface ScheduleService {
    Schedule findById(UUID id);

    List<Schedule> findByMedicOfficeId(UUID medicOfficeId);

    List<Schedule> findByWeekday(DayOfWeek weekday);

    List<Schedule> findByMedicOfficeIdAndWeekday(UUID medicOfficeId, DayOfWeek weekday);

    List<Schedule> findAll();

    Schedule create(UUID medicOfficeId, DayOfWeek weekday, java.time.LocalTime startTime, java.time.LocalTime endTime);

    Schedule update(Schedule schedule);

    void delete(UUID id);
}
