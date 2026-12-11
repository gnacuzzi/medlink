package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Schedule;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleService {

    Optional<Schedule> findById(UUID id);

    List<Schedule> getMedicSchedules(UUID medicId);

    List<Schedule> getMedicSchedulesForDay(UUID medicId, DayOfWeek weekday);

    List<Schedule> createSchedules(CreateSchedulesCommand command, String actorUsername);

    Schedule updateSchedule(UUID scheduleId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime);

    void deleteSchedule(UUID scheduleId, String actorUsername);

    void deleteScheduleSlot(UUID scheduleId, LocalTime slotStartTime, String actorUsername);

    void updateAllMedicSchedules(UUID medicId, List<Schedule> newSchedules);

    boolean isMedicAvailable(UUID medicId, DayOfWeek weekday, LocalTime time);

    void validateSchedules(UUID medicId, List<Schedule> schedules);

    boolean hasScheduleOverlaps(UUID medicId, List<DayOfWeek> weekdays, LocalTime startTime, LocalTime endTime);

    boolean canMedicAccessByUsername(String username, UUID scheduleId);
}
