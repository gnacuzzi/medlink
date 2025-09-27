package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ScheduleDao;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.ScheduleConflictException;
import ar.edu.itba.paw.model.exceptions.ScheduleNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleDao scheduleDao;

    @Autowired
    public ScheduleServiceImpl(final ScheduleDao scheduleDao) {
        this.scheduleDao = scheduleDao;
    }

    @Transactional
    @Override
    public Schedule findById(UUID id) {
        if (id == null) {
            throw new InvalidParameterException("Schedule ID cannot be null");
        }
        Schedule schedule = scheduleDao.findById(id);
        if (schedule == null) {
            throw new ScheduleNotFoundException("Schedule with ID " + id + " not found");
        }
        return schedule;
    }

    @Transactional
    @Override
    public List<Schedule> getMedicSchedules(UUID medicId) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        return scheduleDao.findByMedicId(medicId);
    }

    @Transactional
    @Override
    public List<Schedule> getMedicSchedulesForDay(UUID medicId, DayOfWeek weekday) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        if (weekday == null) {
            throw new InvalidParameterException("Weekday cannot be null");
        }
        return scheduleDao.findByMedicIdAndWeekday(medicId, weekday);
    }

    @Transactional
    @Override
    public Schedule createSchedule(UUID medicId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        validateScheduleParameters(medicId, weekday, startTime, endTime);
        
        validateTimeLogic(startTime, endTime);
        
        if (scheduleDao.hasTimeConflict(medicId, weekday, startTime, endTime, null)) {
            throw new ScheduleConflictException("Schedule conflicts with existing schedule for " + weekday);
        }
        
        return scheduleDao.create(medicId, weekday, startTime, endTime);
    }

    @Transactional
    @Override
    public Schedule updateSchedule(UUID scheduleId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        if (scheduleId == null) {
            throw new InvalidParameterException("Schedule ID cannot be null");
        }
        
        Schedule existingSchedule = findById(scheduleId);
        
        validateScheduleParameters(existingSchedule.getMedicId(), weekday, startTime, endTime);
        
        validateTimeLogic(startTime, endTime);
        
        if (scheduleDao.hasTimeConflict(existingSchedule.getMedicId(), weekday, startTime, endTime, scheduleId)) {
            throw new ScheduleConflictException("Schedule conflicts with existing schedule for " + weekday);
        }
        
        existingSchedule.setWeekday(weekday);
        existingSchedule.setStartTime(startTime);
        existingSchedule.setEndTime(endTime);
        
        return scheduleDao.update(existingSchedule);
    }

    @Transactional
    @Override
    public void deleteSchedule(UUID scheduleId) {
        if (scheduleId == null) {
            throw new InvalidParameterException("Schedule ID cannot be null");
        }
        
        findById(scheduleId);
        
        scheduleDao.delete(scheduleId);
    }

    @Transactional
    @Override
    public void updateAllMedicSchedules(UUID medicId, List<Schedule> newSchedules) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        
        if (newSchedules == null) {
            throw new InvalidParameterException("Schedules list cannot be null");
        }
        
        validateSchedules(medicId, newSchedules);
        
        scheduleDao.deleteByMedicId(medicId);
        
        for (Schedule schedule : newSchedules) {
            scheduleDao.create(medicId, schedule.getWeekday(), schedule.getStartTime(), schedule.getEndTime());
        }
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isMedicAvailable(UUID medicId, DayOfWeek weekday, LocalTime time) {
        if (medicId == null || weekday == null || time == null) {
            return false;
        }
        return scheduleDao.isMedicAvailableAt(medicId, weekday, time);
    }

    @Transactional(readOnly = true)
    @Override
    public void validateSchedules(UUID medicId, List<Schedule> schedules) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        
        if (schedules == null) {
            throw new InvalidParameterException("Schedules list cannot be null");
        }
        
        for (Schedule schedule : schedules) {
            validateScheduleParameters(medicId, schedule.getWeekday(), schedule.getStartTime(), schedule.getEndTime());
            validateTimeLogic(schedule.getStartTime(), schedule.getEndTime());
        }
        
        for (int i = 0; i < schedules.size(); i++) {
            for (int j = i + 1; j < schedules.size(); j++) {
                Schedule schedule1 = schedules.get(i);
                Schedule schedule2 = schedules.get(j);
                
                if (schedule1.getWeekday() == schedule2.getWeekday()) {
                    if (timesOverlap(schedule1.getStartTime(), schedule1.getEndTime(),
                                   schedule2.getStartTime(), schedule2.getEndTime())) {
                        throw new ScheduleConflictException("Conflicting schedules for " + schedule1.getWeekday());
                    }
                }
            }
        }
    }

    private void validateScheduleParameters(UUID medicId, DayOfWeek weekday, LocalTime startTime, LocalTime endTime) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        
        if (weekday == null) {
            throw new InvalidParameterException("Weekday cannot be null");
        }
        
        if (startTime == null) {
            throw new InvalidParameterException("Start time cannot be null");
        }
        
        if (endTime == null) {
            throw new InvalidParameterException("End time cannot be null");
        }
    }

    private void validateTimeLogic(LocalTime startTime, LocalTime endTime) {
        if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
            throw new InvalidParameterException("Start time must be before end time");
        }
    }

    private boolean timesOverlap(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
