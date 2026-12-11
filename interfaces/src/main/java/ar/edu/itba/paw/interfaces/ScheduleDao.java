package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Schedule;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleDao {
    
    Optional<Schedule> findById(UUID id);
    
    List<Schedule> findByMedicId(UUID medicId);
    
    List<Schedule> findByMedicIdAndWeekday(UUID medicId, DayOfWeek weekday);
    
    Schedule create(UUID medicId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime);
    
    Schedule update(UUID id, DayOfWeek weekday, LocalTime startTime, LocalTime endTime);
    
    void delete(UUID id);

    void removeInterval(UUID id, LocalTime startTime, LocalTime endTime);
    
    void deleteByMedicId(UUID medicId);

    boolean hasTimeConflict(UUID medicId, DayOfWeek weekday, LocalTime startTime, 
                           LocalTime endTime, UUID excludeScheduleId);

    boolean isMedicAvailableAt(UUID medicId, DayOfWeek weekday, LocalTime time);
    
    boolean canMedicAccessScheduleByUsername(String username, UUID scheduleId);
}
