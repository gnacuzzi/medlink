package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CreateSchedulesCommand;
import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.ScheduleDao;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ScheduleServiceImplTest {

    // Test constants
    private static final UUID MEDIC_ID = UUID.randomUUID();
    private static final String MEDIC_EMAIL = "medic@example.com";
    private static final DayOfWeek MONDAY = DayOfWeek.MONDAY;
    private static final LocalTime START_TIME = LocalTime.of(9, 0);
    private static final LocalTime END_TIME = LocalTime.of(17, 0);
    private static final LocalTime CONFLICT_START = LocalTime.of(16, 0);
    private static final LocalTime CONFLICT_END = LocalTime.of(18, 0);

    @InjectMocks
    private ScheduleServiceImpl scheduleService;

    @Mock
    private ScheduleDao scheduleDaoMock;

    @Mock
    private MedicDao medicDaoMock;

    @Test
    public void testCreateScheduleSuccess() {
        // 1. Precondiciones
        Schedule expectedSchedule = new Schedule();
        expectedSchedule.setId(UUID.randomUUID());
        expectedSchedule.setMedicId(MEDIC_ID);
        expectedSchedule.setWeekday(MONDAY);
        expectedSchedule.setStartTime(START_TIME);
        expectedSchedule.setEndTime(END_TIME);

        when(scheduleDaoMock.hasTimeConflict(MEDIC_ID, MONDAY, START_TIME, END_TIME, null)).thenReturn(false);
        when(scheduleDaoMock.create(MEDIC_ID, MONDAY, START_TIME, END_TIME)).thenReturn(expectedSchedule);
        when(medicDaoMock.findByEmail(MEDIC_EMAIL)).thenReturn(Optional.of(new Medic(MEDIC_ID)));

        // 2. Ejercitar la class under test
        List<Schedule> result = scheduleService.createSchedules(
                command(MEDIC_ID, List.of(MONDAY), START_TIME, END_TIME), MEDIC_EMAIL);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(MEDIC_ID, result.get(0).getMedicId());
        assertEquals(MONDAY, result.get(0).getWeekday());
    }

    @Test
    public void testCreateScheduleNullMedicId() {
        // 1. Precondiciones - medicId es null

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.createSchedules(command(null, List.of(MONDAY), START_TIME, END_TIME), MEDIC_EMAIL)
        );
        assertEquals("Medic ID cannot be null", e.getMessage());
    }

    @Test
    public void testCreateScheduleStartTimeAfterEndTime() {
        // 1. Precondiciones
        LocalTime invalidStartTime = LocalTime.of(18, 0);
        LocalTime invalidEndTime = LocalTime.of(9, 0);

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.createSchedules(command(MEDIC_ID, List.of(MONDAY), invalidStartTime, invalidEndTime), MEDIC_EMAIL)
        );
        assertEquals("Start time must be before end time", e.getMessage());
    }

    @Test
    public void testCreateScheduleTimeConflict() {
        // 1. Precondiciones
        when(scheduleDaoMock.hasTimeConflict(MEDIC_ID, MONDAY, CONFLICT_START, CONFLICT_END, null)).thenReturn(true);
        when(medicDaoMock.findByEmail(MEDIC_EMAIL)).thenReturn(Optional.of(new Medic(MEDIC_ID)));

        // 2. Ejercitar la class under test y 3. Postcondiciones
        ScheduleConflictException e = assertThrows(ScheduleConflictException.class, () ->
                scheduleService.createSchedules(command(MEDIC_ID, List.of(MONDAY), CONFLICT_START, CONFLICT_END), MEDIC_EMAIL)
        );
        assertEquals("Schedule conflicts with existing schedule for MONDAY", e.getMessage());
    }

    @Test
    public void testUpdateScheduleSuccess() {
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
        when(scheduleDaoMock.hasTimeConflict(MEDIC_ID, newWeekday, newStartTime, newEndTime, scheduleId))
                .thenReturn(false);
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
    public void testUpdateScheduleNotFound() {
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
    public void testUpdateScheduleNullScheduleId() {
        // 1. Precondiciones - scheduleId es null

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.updateSchedule(null, MONDAY, START_TIME, END_TIME)
        );
        assertEquals("Schedule ID cannot be null", e.getMessage());
    }

    @Test
    public void testUpdateAllMedicSchedulesNullMedicId() {
        // 1. Precondiciones
        List<Schedule> schedules = List.of(new Schedule());

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.updateAllMedicSchedules(null, schedules)
        );
        assertEquals("Medic ID cannot be null", e.getMessage());
    }

    @Test
    public void testUpdateAllMedicSchedulesNullSchedulesList() {
        // 1. Precondiciones - schedules list es null

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.updateAllMedicSchedules(MEDIC_ID, null)
        );
        assertEquals("Schedules list cannot be null", e.getMessage());
    }

    @Test
    public void testUpdateAllMedicSchedulesConflictingSchedules() {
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
    public void testValidateSchedulesNullMedicId() {
        // 1. Precondiciones
        List<Schedule> schedules = List.of(new Schedule());

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.validateSchedules(null, schedules)
        );
        assertEquals("Medic ID cannot be null", e.getMessage());
    }

    @Test
    public void testValidateSchedulesNullSchedulesList() {
        // 1. Precondiciones - schedules list es null

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                scheduleService.validateSchedules(MEDIC_ID, null)
        );
        assertEquals("Schedules list cannot be null", e.getMessage());
    }

    @Test
    public void testValidateSchedulesNullWeekday() {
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
    public void testValidateSchedulesStartTimeAfterEndTime() {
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
    public void testValidateSchedulesOverlapConflict() {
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

    @Test
    public void testCreateSchedulesSuccess() {
        // 1. Precondiciones
        List<DayOfWeek> weekdays = List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY);

        Schedule schedule1 = new Schedule();
        schedule1.setId(UUID.randomUUID());
        schedule1.setMedicId(MEDIC_ID);
        schedule1.setWeekday(DayOfWeek.MONDAY);
        schedule1.setStartTime(START_TIME);
        schedule1.setEndTime(END_TIME);

        Schedule schedule2 = new Schedule();
        schedule2.setId(UUID.randomUUID());
        schedule2.setMedicId(MEDIC_ID);
        schedule2.setWeekday(DayOfWeek.TUESDAY);
        schedule2.setStartTime(START_TIME);
        schedule2.setEndTime(END_TIME);

        Schedule schedule3 = new Schedule();
        schedule3.setId(UUID.randomUUID());
        schedule3.setMedicId(MEDIC_ID);
        schedule3.setWeekday(DayOfWeek.WEDNESDAY);
        schedule3.setStartTime(START_TIME);
        schedule3.setEndTime(END_TIME);

        when(scheduleDaoMock.hasTimeConflict(eq(MEDIC_ID), eq(DayOfWeek.MONDAY), eq(START_TIME), eq(END_TIME),
                eq(null))).thenReturn(false);
        when(scheduleDaoMock.hasTimeConflict(eq(MEDIC_ID), eq(DayOfWeek.TUESDAY), eq(START_TIME), eq(END_TIME),
                eq(null))).thenReturn(false);
        when(scheduleDaoMock.hasTimeConflict(eq(MEDIC_ID), eq(DayOfWeek.WEDNESDAY), eq(START_TIME), eq(END_TIME),
                eq(null))).thenReturn(false);

        when(scheduleDaoMock.create(eq(MEDIC_ID), eq(DayOfWeek.MONDAY), eq(START_TIME), eq(END_TIME)))
                .thenReturn(schedule1);
        when(scheduleDaoMock.create(eq(MEDIC_ID), eq(DayOfWeek.TUESDAY), eq(START_TIME), eq(END_TIME)))
                .thenReturn(schedule2);
        when(scheduleDaoMock.create(eq(MEDIC_ID), eq(DayOfWeek.WEDNESDAY), eq(START_TIME), eq(END_TIME)))
                .thenReturn(schedule3);
        when(medicDaoMock.findByEmail(MEDIC_EMAIL)).thenReturn(Optional.of(new Medic(MEDIC_ID)));

        // 2. Ejercitar la class under test
        List<Schedule> result = scheduleService.createSchedules(
                command(MEDIC_ID, weekdays, START_TIME, END_TIME), MEDIC_EMAIL);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(MEDIC_ID, result.get(0).getMedicId());
        assertEquals(DayOfWeek.MONDAY, result.get(0).getWeekday());
        assertEquals(DayOfWeek.TUESDAY, result.get(1).getWeekday());
        assertEquals(DayOfWeek.WEDNESDAY, result.get(2).getWeekday());
    }

    @Test
    public void testCreateSchedulesNullMedicId() {
        // 1. Precondiciones
        List<DayOfWeek> weekdays = List.of(MONDAY);

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> {
            scheduleService.createSchedules(command(null, weekdays, START_TIME, END_TIME), MEDIC_EMAIL);
        });
        assertEquals("Medic ID cannot be null", exception.getMessage());
    }

    @Test
    public void testCreateSchedulesNullWeekdaysList() {
        // 1. Precondiciones

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> {
            scheduleService.createSchedules(command(MEDIC_ID, null, START_TIME, END_TIME), MEDIC_EMAIL);
        });
        assertEquals("Weekdays list cannot be null or empty", exception.getMessage());
    }

    @Test
    public void testCreateSchedulesEmptyWeekdaysList() {
        // 1. Precondiciones
        List<DayOfWeek> emptyWeekdays = List.of();

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> {
            scheduleService.createSchedules(command(MEDIC_ID, emptyWeekdays, START_TIME, END_TIME), MEDIC_EMAIL);
        });
        assertEquals("Weekdays list cannot be null or empty", exception.getMessage());
    }

    @Test
    public void testCreateSchedulesNullStartTime() {
        // 1. Precondiciones
        List<DayOfWeek> weekdays = List.of(MONDAY);

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> {
            scheduleService.createSchedules(command(MEDIC_ID, weekdays, null, END_TIME), MEDIC_EMAIL);
        });
        assertEquals("Start time cannot be null", exception.getMessage());
    }

    @Test
    public void testCreateSchedulesNullEndTime() {
        // 1. Precondiciones
        List<DayOfWeek> weekdays = List.of(MONDAY);

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> {
            scheduleService.createSchedules(command(MEDIC_ID, weekdays, START_TIME, null), MEDIC_EMAIL);
        });
        assertEquals("End time cannot be null", exception.getMessage());
    }

    @Test
    public void testCreateSchedulesStartTimeAfterEndTime() {
        // 1. Precondiciones
        List<DayOfWeek> weekdays = List.of(MONDAY);
        LocalTime invalidStartTime = LocalTime.of(18, 0);
        LocalTime invalidEndTime = LocalTime.of(9, 0);

        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> {
            scheduleService.createSchedules(command(MEDIC_ID, weekdays, invalidStartTime, invalidEndTime), MEDIC_EMAIL);
        });
        assertEquals("Start time must be before end time", exception.getMessage());
    }

    @Test
    public void testCreateSchedulesTimeConflict() {
        // 1. Precondiciones
        List<DayOfWeek> weekdays = List.of(MONDAY);

        when(scheduleDaoMock.hasTimeConflict(eq(MEDIC_ID), eq(MONDAY), eq(CONFLICT_START), eq(CONFLICT_END), eq(null)))
                .thenReturn(true);
        when(medicDaoMock.findByEmail(MEDIC_EMAIL)).thenReturn(Optional.of(new Medic(MEDIC_ID)));

        // 2. Ejercitar la class under test y 3. Postcondiciones
        ScheduleConflictException exception = assertThrows(ScheduleConflictException.class, () -> {
            scheduleService.createSchedules(command(MEDIC_ID, weekdays, CONFLICT_START, CONFLICT_END), MEDIC_EMAIL);
        });
        assertEquals("Schedule conflicts with existing schedule for MONDAY", exception.getMessage());
    }

    @Test
    public void testCreateSchedulesLeavesStoreUnchangedWhenLaterDayConflicts() {
        // 1. Precondiciones
        List<DayOfWeek> weekdays = List.of(MONDAY, DayOfWeek.TUESDAY);
        Schedule existing = schedule(UUID.randomUUID(), CONFLICT_START, CONFLICT_END);
        existing.setWeekday(DayOfWeek.TUESDAY);
        List<Schedule> store = givenStoredSchedules(existing);

        // 2. Ejercitar la class under test
        assertThrows(ScheduleConflictException.class, () -> scheduleService.createSchedules(
                command(MEDIC_ID, weekdays, START_TIME, END_TIME), MEDIC_EMAIL));

        // 3. Postcondiciones
        assertEquals(1, store.size());
        assertBlocks(store, DayOfWeek.TUESDAY, "16:00-18:00");
    }

    @Test
    public void testCreateSchedulesRejectsDifferentMedic() {
        // 1. Precondiciones
        List<Schedule> store = givenStoredSchedules(new Medic(UUID.randomUUID()));

        // 2. Ejercitar la class under test
        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class, () ->
                scheduleService.createSchedules(
                        command(MEDIC_ID, List.of(MONDAY), START_TIME, END_TIME), MEDIC_EMAIL));

        // 3. Postcondiciones
        assertEquals("A medic cannot create schedules for another medic", exception.getMessage());
        assertTrue(store.isEmpty());
    }

    @Test
    public void testDeleteScheduleSuccess() {
        // 1. Precondiciones
        UUID scheduleId = UUID.randomUUID();
        List<Schedule> store = givenStoredSchedules(schedule(scheduleId, START_TIME, END_TIME));

        // 2. Ejercitar la class under test
        scheduleService.deleteSchedule(scheduleId, MEDIC_EMAIL);

        // 3. Postcondiciones
        assertTrue(store.isEmpty());
    }

    @Test
    public void testDeleteScheduleRejectsNonOwner() {
        // 1. Precondiciones
        UUID scheduleId = UUID.randomUUID();
        List<Schedule> store = givenStoredSchedules(new Medic(UUID.randomUUID()),
                schedule(scheduleId, START_TIME, END_TIME));

        // 2. Ejercitar la class under test
        assertThrows(ForbiddenOperationException.class,
                () -> scheduleService.deleteSchedule(scheduleId, MEDIC_EMAIL));

        // 3. Postcondiciones
        assertBlocks(store, MONDAY, "09:00-17:00");
    }

    @Test
    public void testDeleteScheduleSlotTrimsBeginning() {
        UUID scheduleId = UUID.randomUUID();
        List<Schedule> store = givenStoredSchedules(medicWithDuration(30),
                schedule(scheduleId, START_TIME, END_TIME));

        scheduleService.deleteScheduleSlot(scheduleId, START_TIME, MEDIC_EMAIL);

        assertBlocks(store, MONDAY, "09:30-17:00");
    }

    @Test
    public void testDeleteScheduleSlotTrimsEnd() {
        UUID scheduleId = UUID.randomUUID();
        List<Schedule> store = givenStoredSchedules(medicWithDuration(30),
                schedule(scheduleId, START_TIME, END_TIME));

        scheduleService.deleteScheduleSlot(scheduleId, LocalTime.of(16, 30), MEDIC_EMAIL);

        assertBlocks(store, MONDAY, "09:00-16:30");
    }

    @Test
    public void testDeleteScheduleSlotSplitsMiddle() {
        UUID scheduleId = UUID.randomUUID();
        List<Schedule> store = givenStoredSchedules(medicWithDuration(45),
                schedule(scheduleId, START_TIME, END_TIME));

        scheduleService.deleteScheduleSlot(scheduleId, LocalTime.of(12, 0), MEDIC_EMAIL);

        assertBlocks(store, MONDAY, "09:00-12:00", "12:45-17:00");
    }

    @Test
    public void testDeleteScheduleSlotRejectsStartOutsideAppointmentGrid() {
        UUID scheduleId = UUID.randomUUID();
        List<Schedule> store = givenStoredSchedules(medicWithDuration(30),
                schedule(scheduleId, START_TIME, END_TIME));

        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () ->
                scheduleService.deleteScheduleSlot(scheduleId, LocalTime.of(9, 15), MEDIC_EMAIL));

        assertEquals("Slot start time must match the medic appointment grid", exception.getMessage());
        assertBlocks(store, MONDAY, "09:00-17:00");
    }

    @Test
    public void testDeleteScheduleSlotRejectsOverlappingRightReplacement() {
        UUID scheduleId = UUID.randomUUID();
        List<Schedule> store = givenStoredSchedules(medicWithDuration(45),
                schedule(scheduleId, START_TIME, END_TIME),
                schedule(UUID.randomUUID(), LocalTime.of(13, 0), LocalTime.of(14, 0)));

        assertThrows(ScheduleConflictException.class,
                () -> scheduleService.deleteScheduleSlot(scheduleId, LocalTime.NOON, MEDIC_EMAIL));

        assertBlocks(store, MONDAY, "09:00-17:00", "13:00-14:00");
    }

    @Test
    public void testDeleteScheduleSlotRejectsOverlappingLeftReplacement() {
        UUID scheduleId = UUID.randomUUID();
        List<Schedule> store = givenStoredSchedules(medicWithDuration(45),
                schedule(scheduleId, START_TIME, END_TIME),
                schedule(UUID.randomUUID(), LocalTime.of(10, 0), LocalTime.of(11, 0)));

        assertThrows(ScheduleConflictException.class,
                () -> scheduleService.deleteScheduleSlot(scheduleId, LocalTime.NOON, MEDIC_EMAIL));

        assertBlocks(store, MONDAY, "09:00-17:00", "10:00-11:00");
    }

    @Test
    public void testCreateScheduleMergesWithBothNeighbours() {
        List<Schedule> store = givenStoredSchedules(
                schedule(UUID.randomUUID(), LocalTime.of(8, 0), LocalTime.of(10, 30)),
                schedule(UUID.randomUUID(), LocalTime.of(11, 0), LocalTime.of(16, 0)));
        UUID firstId = store.get(0).getId();

        List<Schedule> result = scheduleService.createSchedules(
                command(MEDIC_ID, List.of(MONDAY), LocalTime.of(10, 30), LocalTime.of(11, 0)), MEDIC_EMAIL);

        assertEquals(1, result.size());
        assertEquals(firstId, result.get(0).getId());
        assertBlocks(store, MONDAY, "08:00-16:00");
    }

    @Test
    public void testCreateScheduleMergesChainOfFragments() {
        List<Schedule> store = givenStoredSchedules(
                schedule(UUID.randomUUID(), LocalTime.of(8, 0), LocalTime.of(10, 30)),
                schedule(UUID.randomUUID(), LocalTime.of(10, 30), LocalTime.of(11, 0)),
                schedule(UUID.randomUUID(), LocalTime.of(11, 30), LocalTime.of(16, 0)));

        List<Schedule> result = scheduleService.createSchedules(
                command(MEDIC_ID, List.of(MONDAY), LocalTime.of(11, 0), LocalTime.of(11, 30)), MEDIC_EMAIL);

        assertEquals(LocalTime.of(8, 0), result.get(0).getStartTime());
        assertEquals(LocalTime.of(16, 0), result.get(0).getEndTime());
        assertBlocks(store, MONDAY, "08:00-16:00");
    }

    @Test
    public void testCreateScheduleExtendsFollowingBlock() {
        List<Schedule> store = givenStoredSchedules(
                schedule(UUID.randomUUID(), LocalTime.of(9, 0), LocalTime.of(12, 0)));

        scheduleService.createSchedules(
                command(MEDIC_ID, List.of(MONDAY), LocalTime.of(8, 30), LocalTime.of(9, 0)), MEDIC_EMAIL);

        assertBlocks(store, MONDAY, "08:30-12:00");
    }

    @Test
    public void testCreateScheduleExtendsPreviousBlock() {
        List<Schedule> store = givenStoredSchedules(
                schedule(UUID.randomUUID(), LocalTime.of(9, 0), LocalTime.of(12, 0)));

        scheduleService.createSchedules(
                command(MEDIC_ID, List.of(MONDAY), LocalTime.of(12, 0), LocalTime.of(12, 30)), MEDIC_EMAIL);

        assertBlocks(store, MONDAY, "09:00-12:30");
    }

    @Test
    public void testCreateScheduleKeepsSeparateBlockWhenNotAdjacent() {
        List<Schedule> store = givenStoredSchedules(
                schedule(UUID.randomUUID(), LocalTime.of(9, 0), LocalTime.of(12, 0)));

        scheduleService.createSchedules(
                command(MEDIC_ID, List.of(MONDAY), LocalTime.of(13, 0), LocalTime.of(14, 0)), MEDIC_EMAIL);

        assertBlocks(store, MONDAY, "09:00-12:00", "13:00-14:00");
    }

    @Test
    public void testCreateScheduleMergesOnlyWithinSameWeekday() {
        List<Schedule> store = givenStoredSchedules(
                schedule(UUID.randomUUID(), LocalTime.of(8, 0), LocalTime.of(10, 0)));

        scheduleService.createSchedules(
                command(MEDIC_ID, List.of(MONDAY, DayOfWeek.TUESDAY), LocalTime.of(10, 0), LocalTime.of(11, 0)),
                MEDIC_EMAIL);

        assertBlocks(store, MONDAY, "08:00-11:00");
        assertBlocks(store, DayOfWeek.TUESDAY, "10:00-11:00");
    }

    private List<Schedule> givenStoredSchedules(final Schedule... schedules) {
        return givenStoredSchedules(new Medic(MEDIC_ID), schedules);
    }

    private List<Schedule> givenStoredSchedules(final Medic actor, final Schedule... schedules) {
        final List<Schedule> store = new ArrayList<>(List.of(schedules));
        when(medicDaoMock.findByEmail(MEDIC_EMAIL)).thenReturn(Optional.of(actor));
        lenient().when(scheduleDaoMock.findById(any(UUID.class))).thenAnswer(invocation ->
                store.stream().filter(s -> s.getId().equals(invocation.getArgument(0))).findFirst());
        lenient().when(scheduleDaoMock.hasTimeConflict(eq(MEDIC_ID), any(), any(), any(), nullable(UUID.class)))
                .thenAnswer(invocation -> {
                    DayOfWeek weekday = invocation.getArgument(1);
                    LocalTime start = invocation.getArgument(2);
                    LocalTime end = invocation.getArgument(3);
                    UUID excludedId = invocation.getArgument(4);
                    return store.stream().anyMatch(s -> s.getWeekday() == weekday
                            && !s.getId().equals(excludedId)
                            && s.getStartTime().isBefore(end) && start.isBefore(s.getEndTime()));
                });
        lenient().when(scheduleDaoMock.findByMedicIdAndWeekday(eq(MEDIC_ID), any())).thenAnswer(invocation ->
                store.stream()
                        .filter(s -> s.getWeekday() == (DayOfWeek) invocation.getArgument(1))
                        .sorted(Comparator.comparing(Schedule::getStartTime))
                        .collect(Collectors.toList()));
        lenient().when(scheduleDaoMock.create(eq(MEDIC_ID), any(), any(), any())).thenAnswer(invocation -> {
            final Schedule created = schedule(UUID.randomUUID(), invocation.getArgument(2), invocation.getArgument(3));
            created.setWeekday(invocation.getArgument(1));
            store.add(created);
            return created;
        });
        lenient().when(scheduleDaoMock.update(any(), any(), any(), any())).thenAnswer(invocation -> {
            final UUID id = invocation.getArgument(0);
            final Schedule updated = store.stream().filter(s -> s.getId().equals(id)).findFirst()
                    .orElseThrow(IllegalStateException::new);
            updated.setWeekday(invocation.getArgument(1));
            updated.setStartTime(invocation.getArgument(2));
            updated.setEndTime(invocation.getArgument(3));
            return updated;
        });
        lenient().doAnswer(invocation -> store.removeIf(s -> s.getId().equals(invocation.getArgument(0))))
                .when(scheduleDaoMock).delete(any());
        lenient().doAnswer(invocation -> {
            UUID id = invocation.getArgument(0);
            Schedule original = store.stream().filter(s -> s.getId().equals(id)).findFirst()
                    .orElseThrow(IllegalStateException::new);
            LocalTime removedStart = invocation.getArgument(1);
            LocalTime removedEnd = invocation.getArgument(2);
            store.remove(original);
            if (original.getStartTime().isBefore(removedStart)) {
                addStoredBlock(store, original, original.getStartTime(), removedStart);
            }
            if (removedEnd.isBefore(original.getEndTime())) {
                addStoredBlock(store, original, removedEnd, original.getEndTime());
            }
            return null;
        }).when(scheduleDaoMock).removeInterval(any(UUID.class), any(LocalTime.class), any(LocalTime.class));
        return store;
    }

    private static void addStoredBlock(final List<Schedule> store, final Schedule original,
                                       final LocalTime start, final LocalTime end) {
        Schedule block = new Schedule(original.getMedicId(), original.getWeekday(), start, end);
        block.setId(UUID.randomUUID());
        store.add(block);
    }

    private void assertBlocks(final List<Schedule> store, final DayOfWeek weekday, final String... expected) {
        final List<String> actual = store.stream()
                .filter(s -> s.getWeekday() == weekday)
                .sorted(Comparator.comparing(Schedule::getStartTime))
                .map(s -> s.getStartTime() + "-" + s.getEndTime())
                .collect(Collectors.toList());
        assertEquals(List.of(expected), actual);
    }

    private Medic medicWithDuration(final int minutes) {
        Medic medic = new Medic(MEDIC_ID);
        medic.setAppointmentDuration(LocalTime.of(minutes / 60, minutes % 60));
        return medic;
    }

    private Schedule schedule(final UUID scheduleId,
                              final LocalTime startTime,
                              final LocalTime endTime) {
        Schedule schedule = new Schedule();
        schedule.setId(scheduleId);
        schedule.setMedicId(MEDIC_ID);
        schedule.setWeekday(MONDAY);
        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);
        return schedule;
    }

    private CreateSchedulesCommand command(final UUID medicId,
                                           final List<DayOfWeek> weekdays,
                                           final LocalTime startTime,
                                           final LocalTime endTime) {
        return new CreateSchedulesCommand(medicId, weekdays, startTime, endTime);
    }

}
