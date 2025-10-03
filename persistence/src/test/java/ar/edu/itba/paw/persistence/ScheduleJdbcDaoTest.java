package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.insertTestSchedule;
import static ar.edu.itba.paw.persistence.TestUtils.insertTestUserAndMedic;
import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class ScheduleJdbcDaoTest {
    private static final DayOfWeek WEEKDAY = DayOfWeek.MONDAY;

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ScheduleJdbcDao scheduleJdbcDao;

    @Autowired
    private DataSource ds;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }


    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);

        // 2. Ejercitar la class under test
        Schedule schedule = scheduleJdbcDao.create(medicId, WEEKDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));

        //3. Postcondiciones
        assertNotNull(schedule);
        assertEquals(medicId, schedule.getMedicId());
        assertEquals(WEEKDAY, schedule.getWeekday());
        assertEquals(LocalTime.of(9, 0), schedule.getStartTime());
        assertEquals(LocalTime.of(17, 0), schedule.getEndTime());
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        UUID scheduleId = insertTestSchedule(jdbcTemplate,medicId, WEEKDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));

        // 2. Ejercitar la class under test
        scheduleJdbcDao.delete(scheduleId);

        // 3. Postcondiciones
        try {
            Schedule deletedSchedule = scheduleJdbcDao.findById(scheduleId);
            fail("Expected schedule to be deleted");
        } catch (Exception e) {
        }
    }

    @Rollback
    @Test
    public void testDeleteByMedicId(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));
        
        // 2. Ejercitar la class under test
        scheduleJdbcDao.deleteByMedicId(medicId);

        // 3. Postcondiciones
        List<Schedule> afterDelete = scheduleJdbcDao.findByMedicId(medicId);
        assertEquals(0, afterDelete.size());
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        UUID scheduleId = insertTestSchedule(jdbcTemplate,medicId, WEEKDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));

        // 2. Ejercitar la class under test
        Schedule foundSchedule = scheduleJdbcDao.findById(scheduleId);

        //3. Postcondiciones
        assertNotNull(foundSchedule);
        assertEquals(scheduleId, foundSchedule.getId());
        assertEquals(medicId, foundSchedule.getMedicId());
        assertEquals(WEEKDAY, foundSchedule.getWeekday());
    }

    @Rollback
    @Test
    public void testFindByMedicId(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));

        // 2. Ejercitar la class under test
        List<Schedule> schedules = scheduleJdbcDao.findByMedicId(medicId);

        //3. Postcondiciones
        assertNotNull(schedules);
        assertEquals(2, schedules.size());
        assertTrue(schedules.stream().allMatch(s -> s.getMedicId().equals(medicId)));
    }

    @Rollback
    @Test
    public void testFindByMedicIdAndWeekday(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));

        // 2. Ejercitar la class under test
        List<Schedule> mondaySchedules = scheduleJdbcDao.findByMedicIdAndWeekday(medicId, DayOfWeek.MONDAY);

        //3. Postcondiciones
        assertNotNull(mondaySchedules);
        assertEquals(1, mondaySchedules.size());
        assertEquals(DayOfWeek.MONDAY, mondaySchedules.get(0).getWeekday());
        assertEquals(medicId, mondaySchedules.get(0).getMedicId());
    }

    @Rollback
    @Test
    public void testHasTimeConflict(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        insertTestSchedule(jdbcTemplate,medicId, WEEKDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));

        // 2. Ejercitar la class under test
        boolean hasConflict = scheduleJdbcDao.hasTimeConflict(medicId, WEEKDAY, 
                LocalTime.of(10, 0), LocalTime.of(12, 0), null);

        //3. Postcondiciones
        assertTrue(hasConflict);
    }

    @Rollback
    @Test
    public void testHasTimeConflictExcludingItself(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        UUID scheduleId = insertTestSchedule(jdbcTemplate,medicId, WEEKDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));

        // 2. Ejercitar la class under test
        boolean hasConflictExcludingItself = scheduleJdbcDao.hasTimeConflict(medicId, WEEKDAY, 
                LocalTime.of(9, 0), LocalTime.of(17, 0), scheduleId);

        //3. Postcondiciones
        assertFalse(hasConflictExcludingItself);
    }

    @Rollback
    @Test
    public void testIsMedicAvailableAt(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        insertTestSchedule(jdbcTemplate,medicId, WEEKDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));

        // 2. Ejercitar la class under test
        boolean isAvailable = scheduleJdbcDao.isMedicAvailableAt(medicId, WEEKDAY, LocalTime.of(10, 0));

        //3. Postcondiciones
        assertTrue(isAvailable);
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        UUID scheduleId = insertTestSchedule(jdbcTemplate,medicId, WEEKDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));
        
        Schedule schedule = new Schedule();
        schedule.setId(scheduleId);
        schedule.setMedicId(medicId);
        schedule.setWeekday(DayOfWeek.TUESDAY);
        schedule.setStartTime(LocalTime.of(10, 0));
        schedule.setEndTime(LocalTime.of(18, 0));

        // 2. Ejercitar la class under test
        Schedule updatedSchedule = scheduleJdbcDao.update(schedule);

        // 3. Postcondiciones
        assertNotNull(updatedSchedule);
        assertEquals(scheduleId, updatedSchedule.getId());
        assertEquals(DayOfWeek.TUESDAY, updatedSchedule.getWeekday());
        assertEquals(LocalTime.of(10, 0), updatedSchedule.getStartTime());
        assertEquals(LocalTime.of(18, 0), updatedSchedule.getEndTime());
    }

    @Rollback
    @Test
    public void testFindSchedulesByMedicAndWeekdayFilter(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.TUESDAY, LocalTime.of(10, 0), LocalTime.of(18, 0));
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.WEDNESDAY, LocalTime.of(8, 0), LocalTime.of(16, 0));
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.MONDAY, LocalTime.of(18, 0), LocalTime.of(20, 0)); // Another Monday schedule

        // 2. Ejercitar la class under test
        List<Schedule> mondaySchedules = scheduleJdbcDao.findByMedicIdAndWeekday(medicId, DayOfWeek.MONDAY);

        // 3. Postcondiciones
        assertNotNull(mondaySchedules);
        assertEquals(2, mondaySchedules.size());
        assertTrue(mondaySchedules.stream().allMatch(s -> s.getWeekday().equals(DayOfWeek.MONDAY)));
        assertTrue(mondaySchedules.stream().allMatch(s -> s.getMedicId().equals(medicId)));
        assertEquals(LocalTime.of(9, 0), mondaySchedules.get(0).getStartTime());
        assertEquals(LocalTime.of(18, 0), mondaySchedules.get(1).getStartTime());
    }

    @Rollback
    @Test
    public void testHasTimeConflictWithMultipleSchedules(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0));
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(17, 0));
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));

        // 2. Ejercitar la class under test
        boolean hasConflictMorning = scheduleJdbcDao.hasTimeConflict(medicId, DayOfWeek.MONDAY, 
                LocalTime.of(10, 0), LocalTime.of(11, 0), null);

        // 3. Postcondiciones
        assertTrue(hasConflictMorning);
    }

    @Rollback
    @Test
    public void testMedicAvailabilityAcrossMultipleSchedules(){
        // 1. Precondiciones
        UUID medicId = insertTestUserAndMedic(jdbcTemplate);
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0));
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(17, 0));
        insertTestSchedule(jdbcTemplate,medicId, DayOfWeek.TUESDAY, LocalTime.of(10, 0), LocalTime.of(15, 0));

        // 2. Ejercitar la class under test
        boolean availableMondayMorning = scheduleJdbcDao.isMedicAvailableAt(medicId, DayOfWeek.MONDAY, LocalTime.of(10, 30));

        // 3. Postcondiciones
        assertTrue(availableMondayMorning);
    }


}
