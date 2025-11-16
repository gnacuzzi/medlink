package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ScheduleDao;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.ScheduleConflictException;
import ar.edu.itba.paw.model.exceptions.ScheduleNotFoundException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ScheduleServiceImplTest {

    // Test constants
    private static final UUID MEDIC_ID = UUID.randomUUID();
    private static final DayOfWeek MONDAY = DayOfWeek.MONDAY;
    private static final LocalTime START_TIME = LocalTime.of(9, 0);
    private static final LocalTime END_TIME = LocalTime.of(17, 0);
    private static final LocalTime CONFLICT_START = LocalTime.of(16, 0);
    private static final LocalTime CONFLICT_END = LocalTime.of(18, 0);

    @InjectMocks
    private ScheduleServiceImpl scheduleService;

    @Mock
    private ScheduleDao scheduleDaoMock;

    @Test
    public void testCreateScheduleSuccess(){
        // 1. Precondiciones
        Schedule expectedSchedule = new Schedule();
        expectedSchedule.setId(UUID.randomUUID());
        expectedSchedule.setMedicId(MEDIC_ID);
        expectedSchedule.setWeekday(MONDAY);
        expectedSchedule.setStartTime(START_TIME);
        expectedSchedule.setEndTime(END_TIME);
        
        when(scheduleDaoMock.hasTimeConflict(MEDIC_ID, MONDAY, START_TIME, END_TIME, null)).thenReturn(false);
        when(scheduleDaoMock.create(MEDIC_ID, MONDAY, START_TIME, END_TIME)).thenReturn(expectedSchedule);
        
        // 2. Ejercitar la class under test
        Schedule result = scheduleService.createSchedule(MEDIC_ID, MONDAY, START_TIME, END_TIME);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(MEDIC_ID, result.getMedicId());
        assertEquals(MONDAY, result.getWeekday());
        assertEquals(START_TIME, result.getStartTime());
        assertEquals(END_TIME, result.getEndTime());
    }
    
    @Test
    public void testCreateScheduleNullMedicId(){
        // 1. Precondiciones - medicId es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.createSchedule(null, MONDAY, START_TIME, END_TIME)
        );
        assertEquals("Medic ID cannot be null", e.getMessage());
    }
    
    @Test
    public void testCreateScheduleStartTimeAfterEndTime(){
        // 1. Precondiciones
        LocalTime invalidStartTime = LocalTime.of(18, 0);
        LocalTime invalidEndTime = LocalTime.of(9, 0);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.createSchedule(MEDIC_ID, MONDAY, invalidStartTime, invalidEndTime)
        );
        assertEquals("Start time must be before end time", e.getMessage());
    }
    
    @Test
    public void testCreateScheduleTimeConflict(){
        // 1. Precondiciones
        when(scheduleDaoMock.hasTimeConflict(MEDIC_ID, MONDAY, CONFLICT_START, CONFLICT_END, null)).thenReturn(true);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        ScheduleConflictException e = assertThrows(ScheduleConflictException.class, () ->
                scheduleService.createSchedule(MEDIC_ID, MONDAY, CONFLICT_START, CONFLICT_END)
        );
        assertEquals("Schedule conflicts with existing schedule for MONDAY", e.getMessage());
    }

    @Test
    public void testUpdateScheduleSuccess(){
        // 1. Precondiciones
        UUID scheduleId = UUID.randomUUID();
        DayOfWeek newWeekday = DayOfWeek.TUESDAY;
        LocalTime newStartTime = LocalTime.of(10, 0);
        LocalTime newEndTime = LocalTime.of(16, 0);
        
        Schedule existingSchedule = new Schedule();
        existingSchedule.setId(scheduleId);
        existingSchedule.setMedicId(MEDIC_ID);
        existingSchedule.setWeekday(MONDAY);
        existingSchedule.setStartTime(START_TIME);
        existingSchedule.setEndTime(END_TIME);
        
        Schedule updatedSchedule = new Schedule();
        updatedSchedule.setId(scheduleId);
        updatedSchedule.setMedicId(MEDIC_ID);
        updatedSchedule.setWeekday(newWeekday);
        updatedSchedule.setStartTime(newStartTime);
        updatedSchedule.setEndTime(newEndTime);
        
        when(scheduleDaoMock.findById(scheduleId)).thenReturn(Optional.of(existingSchedule));
        when(scheduleDaoMock.hasTimeConflict(MEDIC_ID, newWeekday, newStartTime, newEndTime, scheduleId)).thenReturn(false);
        when(scheduleDaoMock.update(
                org.mockito.ArgumentMatchers.eq(scheduleId),
                org.mockito.ArgumentMatchers.eq(newWeekday),
                org.mockito.ArgumentMatchers.eq(newStartTime),
                org.mockito.ArgumentMatchers.eq(newEndTime)))
                .thenReturn(updatedSchedule);
        
        // 2. Ejercitar la class under test
        Schedule result = scheduleService.updateSchedule(scheduleId, newWeekday, newStartTime, newEndTime);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(scheduleId, result.getId());
        assertEquals(MEDIC_ID, result.getMedicId());
        assertEquals(newWeekday, result.getWeekday());
        assertEquals(newStartTime, result.getStartTime());
        assertEquals(newEndTime, result.getEndTime());
    }
    
    @Test
    public void testUpdateScheduleNotFound(){
        // 1. Precondiciones
        UUID scheduleId = UUID.randomUUID();
        
        when(scheduleDaoMock.findById(scheduleId)).thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        ScheduleNotFoundException e = assertThrows(ScheduleNotFoundException.class, () ->
                scheduleService.updateSchedule(scheduleId, MONDAY, START_TIME, END_TIME)
        );
        assertEquals("Schedule with ID " + scheduleId + " not found", e.getMessage());
    }
    
    @Test
    public void testUpdateScheduleNullScheduleId(){
        // 1. Precondiciones - scheduleId es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.updateSchedule(null, MONDAY, START_TIME, END_TIME)
        );
        assertEquals("Schedule ID cannot be null", e.getMessage());
    }

    @Test
    public void testUpdateAllMedicSchedulesNullMedicId(){
        // 1. Precondiciones
        List<Schedule> schedules = List.of(new Schedule());
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.updateAllMedicSchedules(null, schedules)
        );
        assertEquals("Medic ID cannot be null", e.getMessage());
    }
    
    @Test
    public void testUpdateAllMedicSchedulesNullSchedulesList(){
        // 1. Precondiciones - schedules list es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.updateAllMedicSchedules(MEDIC_ID, null)
        );
        assertEquals("Schedules list cannot be null", e.getMessage());
    }
    
    @Test
    public void testUpdateAllMedicSchedulesConflictingSchedules(){
        // 1. Precondiciones - Schedules que se solapan en el mismo día
        Schedule schedule1 = new Schedule();
        schedule1.setWeekday(MONDAY);
        schedule1.setStartTime(LocalTime.of(9, 0));
        schedule1.setEndTime(LocalTime.of(13, 0));
        
        Schedule schedule2 = new Schedule();
        schedule2.setWeekday(MONDAY);
        schedule2.setStartTime(LocalTime.of(12, 0)); // Se solapa con schedule1
        schedule2.setEndTime(LocalTime.of(16, 0));
        
        List<Schedule> conflictingSchedules = List.of(schedule1, schedule2);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        ScheduleConflictException e = assertThrows(ScheduleConflictException.class, () ->
                scheduleService.updateAllMedicSchedules(MEDIC_ID, conflictingSchedules)
        );
        assertEquals("Conflicting schedules for MONDAY", e.getMessage());
    }

    
    @Test
    public void testValidateSchedulesNullMedicId(){
        // 1. Precondiciones
        List<Schedule> schedules = List.of(new Schedule());
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.validateSchedules(null, schedules)
        );
        assertEquals("Medic ID cannot be null", e.getMessage());
    }
    
    @Test
    public void testValidateSchedulesNullSchedulesList(){
        // 1. Precondiciones - schedules list es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.validateSchedules(MEDIC_ID, null)
        );
        assertEquals("Schedules list cannot be null", e.getMessage());
    }
    
    @Test
    public void testValidateSchedulesNullWeekday(){
        // 1. Precondiciones
        Schedule invalidSchedule = new Schedule();
        invalidSchedule.setWeekday(null); // Null weekday
        invalidSchedule.setStartTime(START_TIME);
        invalidSchedule.setEndTime(END_TIME);
        
        List<Schedule> schedules = List.of(invalidSchedule);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.validateSchedules(MEDIC_ID, schedules)
        );
        assertEquals("Weekday cannot be null", e.getMessage());
    }
    
    @Test
    public void testValidateSchedulesStartTimeAfterEndTime(){
        // 1. Precondiciones
        Schedule invalidSchedule = new Schedule();
        invalidSchedule.setWeekday(MONDAY);
        invalidSchedule.setStartTime(LocalTime.of(18, 0));
        invalidSchedule.setEndTime(LocalTime.of(9, 0)); // End before start
        
        List<Schedule> schedules = List.of(invalidSchedule);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.validateSchedules(MEDIC_ID, schedules)
        );
        assertEquals("Start time must be before end time", e.getMessage());
    }
    
    @Test
    public void testValidateSchedulesOverlapConflict(){
        // 1. Precondiciones - Schedules que se solapan en el mismo día
        Schedule schedule1 = new Schedule();
        schedule1.setWeekday(MONDAY);
        schedule1.setStartTime(LocalTime.of(9, 0));
        schedule1.setEndTime(LocalTime.of(13, 0));
        
        Schedule schedule2 = new Schedule();
        schedule2.setWeekday(MONDAY);
        schedule2.setStartTime(LocalTime.of(12, 30)); // Se solapa con schedule1
        schedule2.setEndTime(LocalTime.of(16, 0));
        
        List<Schedule> conflictingSchedules = List.of(schedule1, schedule2);
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        ScheduleConflictException e = assertThrows(ScheduleConflictException.class, () ->
                scheduleService.validateSchedules(MEDIC_ID, conflictingSchedules)
        );
        assertEquals("Conflicting schedules for MONDAY", e.getMessage());
    }

    @Test
    public void testHasScheduleOverlapsTrue(){
        // 1. Precondiciones
        Schedule existing = new Schedule();
        existing.setWeekday(MONDAY);
        existing.setStartTime(LocalTime.of(10, 0));
        existing.setEndTime(LocalTime.of(12, 0));

        when(scheduleDaoMock.findByMedicId(MEDIC_ID)).thenReturn(List.of(existing));

        // 2. Ejecución
        boolean result = scheduleService.hasScheduleOverlaps(MEDIC_ID, List.of(MONDAY), LocalTime.of(11, 0), LocalTime.of(13, 0));

        // 3. Postcondiciones
        assertTrue(result);
    }

    @Test
    public void testHasScheduleOverlapsFalse(){
        // 1. Precondiciones
        Schedule existing = new Schedule();
        existing.setWeekday(MONDAY);
        existing.setStartTime(LocalTime.of(8, 0));
        existing.setEndTime(LocalTime.of(9, 30));

        when(scheduleDaoMock.findByMedicId(MEDIC_ID)).thenReturn(List.of(existing));

        // 2. Ejecución
        boolean result = scheduleService.hasScheduleOverlaps(MEDIC_ID, List.of(MONDAY), LocalTime.of(10, 0), LocalTime.of(11, 0));

        // 3. Postcondiciones
        assertFalse(result);
    }

}
