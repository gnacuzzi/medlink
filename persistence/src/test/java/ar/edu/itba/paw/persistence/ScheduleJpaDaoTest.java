package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ScheduleDao;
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

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.insertTestSchedule;
import static org.junit.Assert.*;
import static org.junit.Assert.assertFalse;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class ScheduleJpaDaoTest {
    private static final DayOfWeek TEST_WEEKDAY = DayOfWeek.MONDAY;
    private static final DayOfWeek TEST_TUESDAY = DayOfWeek.TUESDAY;
    private static final DayOfWeek TEST_WEDNESDAY = DayOfWeek.WEDNESDAY;

    private static final LocalTime TEST_START_TIME_8 = LocalTime.of(8, 0);
    private static final LocalTime TEST_START_TIME_9 = LocalTime.of(9, 0);
    private static final LocalTime TEST_START_TIME_10 = LocalTime.of(10, 0);
    private static final LocalTime TEST_START_TIME_10_30 = LocalTime.of(10, 30);
    private static final LocalTime TEST_START_TIME_14 = LocalTime.of(14, 0);
    private static final LocalTime TEST_START_TIME_18 = LocalTime.of(18, 0);

    private static final LocalTime TEST_END_TIME_11 = LocalTime.of(11, 0);
    private static final LocalTime TEST_END_TIME_12 = LocalTime.of(12, 0);
    private static final LocalTime TEST_END_TIME_15 = LocalTime.of(15, 0);
    private static final LocalTime TEST_END_TIME_16 = LocalTime.of(16, 0);
    private static final LocalTime TEST_END_TIME_17 = LocalTime.of(17, 0);
    private static final LocalTime TEST_END_TIME_18 = LocalTime.of(18, 0);
    private static final LocalTime TEST_END_TIME_20 = LocalTime.of(20, 0);

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ScheduleDao scheduleDao;

    @Autowired
    private DataSource ds;

    @PersistenceContext
    private EntityManager em;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    private UUID getMedicId1() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT m.id FROM medics m JOIN users u ON m.user_id = u.id WHERE u.email = ?",
                        String.class,
                        "albert@example.com"
                )
        );
    }


    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        // 2. Ejercitar la class under test
        Schedule schedule = scheduleDao.create(medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);
        em.flush();

        //3. Postcondiciones
        assertNotNull(schedule);
        assertEquals(medicId, schedule.getMedicId());
        assertEquals(TEST_WEEKDAY, schedule.getWeekday());
        assertEquals(TEST_START_TIME_9, schedule.getStartTime());
        assertEquals(TEST_END_TIME_17, schedule.getEndTime());
        assertStoredSchedule(schedule.getId(), medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID scheduleId = insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        scheduleDao.delete(scheduleId);
        em.flush();

        // 3. Postcondiciones
        TestUtils.assertRowCount(jdbcTemplate, 0, "schedules", "id = ?", scheduleId);
    }

    @Rollback
    @Test
    public void testRemoveIntervalAtBeginning(){
        UUID medicId = getMedicId1();
        UUID scheduleId = insertTestSchedule(jdbcTemplate, medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        scheduleDao.removeInterval(scheduleId, TEST_START_TIME_9, LocalTime.of(9, 30));
        em.flush();

        assertStoredSchedule(scheduleId, medicId, TEST_WEEKDAY, LocalTime.of(9, 30), TEST_END_TIME_17);
        TestUtils.assertRowCount(jdbcTemplate, 1, "schedules", "medic_id = ? AND weekday = ?", medicId, TEST_WEEKDAY.toString());
    }

    @Rollback
    @Test
    public void testRemoveIntervalAtEnd(){
        UUID medicId = getMedicId1();
        UUID scheduleId = insertTestSchedule(jdbcTemplate, medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        scheduleDao.removeInterval(scheduleId, LocalTime.of(16, 30), TEST_END_TIME_17);
        em.flush();

        assertStoredSchedule(scheduleId, medicId, TEST_WEEKDAY, TEST_START_TIME_9, LocalTime.of(16, 30));
        TestUtils.assertRowCount(jdbcTemplate, 1, "schedules", "medic_id = ? AND weekday = ?", medicId, TEST_WEEKDAY.toString());
    }

    @Rollback
    @Test
    public void testRemoveIntervalInMiddleSplitsSchedule(){
        UUID medicId = getMedicId1();
        UUID scheduleId = insertTestSchedule(jdbcTemplate, medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        scheduleDao.removeInterval(scheduleId, TEST_END_TIME_12, LocalTime.of(12, 30));
        em.flush();

        TestUtils.assertRowCount(jdbcTemplate, 2, "schedules", "medic_id = ? AND weekday = ?", medicId, TEST_WEEKDAY.name());
        assertStoredSchedule(scheduleId, medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_12);
        TestUtils.assertRowCount(jdbcTemplate, 1, "schedules",
                "medic_id = ? AND weekday = ? AND start_time = ? AND end_time = ? AND id <> ?",
                medicId, TEST_WEEKDAY.name(), Time.valueOf(LocalTime.of(12, 30)), Time.valueOf(TEST_END_TIME_17), scheduleId);
    }

    @Rollback
    @Test
    public void testDeleteByMedicId(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);
        insertTestSchedule(jdbcTemplate,medicId, TEST_TUESDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        scheduleDao.deleteByMedicId(medicId);
        em.flush();

        // 3. Postcondiciones
        TestUtils.assertRowCount(jdbcTemplate, 0, "schedules", "medic_id = ?", medicId);
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID scheduleId = insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        Optional<Schedule> foundScheduleOpt = scheduleDao.findById(scheduleId);

        //3. Postcondiciones
        assertTrue(foundScheduleOpt.isPresent());
        Schedule foundSchedule = foundScheduleOpt.get();
        assertEquals(scheduleId, foundSchedule.getId());
        assertEquals(medicId, foundSchedule.getMedicId());
        assertEquals(TEST_WEEKDAY, foundSchedule.getWeekday());
    }

    @Rollback
    @Test
    public void testFindByMedicId(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);
        insertTestSchedule(jdbcTemplate,medicId, TEST_TUESDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        List<Schedule> schedules = scheduleDao.findByMedicId(medicId);

        //3. Postcondiciones
        assertNotNull(schedules);
        assertEquals(2, schedules.size());
        assertTrue(schedules.stream().allMatch(s -> s.getMedicId().equals(medicId)));
    }

    @Rollback
    @Test
    public void testFindByMedicIdAndWeekday(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);
        insertTestSchedule(jdbcTemplate,medicId, TEST_TUESDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        List<Schedule> mondaySchedules = scheduleDao.findByMedicIdAndWeekday(medicId, TEST_WEEKDAY);

        //3. Postcondiciones
        assertNotNull(mondaySchedules);
        assertEquals(1, mondaySchedules.size());
        assertEquals(TEST_WEEKDAY, mondaySchedules.get(0).getWeekday());
        assertEquals(medicId, mondaySchedules.get(0).getMedicId());
    }

    @Rollback
    @Test
    public void testHasTimeConflict(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        boolean hasConflict = scheduleDao.hasTimeConflict(medicId, TEST_WEEKDAY,
                TEST_START_TIME_10, TEST_END_TIME_12, null);

        //3. Postcondiciones
        assertTrue(hasConflict);
    }

    @Rollback
    @Test
    public void testHasTimeConflictExcludingItself(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID scheduleId = insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        boolean hasConflictExcludingItself = scheduleDao.hasTimeConflict(medicId, TEST_WEEKDAY,
                TEST_START_TIME_9, TEST_END_TIME_17, scheduleId);

        //3. Postcondiciones
        assertFalse(hasConflictExcludingItself);
    }

    @Rollback
    @Test
    public void testIsMedicAvailableAt(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        boolean isAvailable = scheduleDao.isMedicAvailableAt(medicId, TEST_WEEKDAY, TEST_START_TIME_10);

        //3. Postcondiciones
        assertTrue(isAvailable);
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID scheduleId = insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        Schedule updatedSchedule = scheduleDao.update(scheduleId, TEST_TUESDAY, TEST_START_TIME_10, TEST_END_TIME_18);
        em.flush();

        // 3. Postcondiciones
        assertNotNull(updatedSchedule);
        assertEquals(scheduleId, updatedSchedule.getId());
        assertEquals(TEST_TUESDAY, updatedSchedule.getWeekday());
        assertEquals(TEST_START_TIME_10, updatedSchedule.getStartTime());
        assertEquals(TEST_END_TIME_18, updatedSchedule.getEndTime());
        assertStoredSchedule(scheduleId, medicId, TEST_TUESDAY, TEST_START_TIME_10, TEST_END_TIME_18);
    }

    @Rollback
    @Test
    public void testFindSchedulesByMedicAndWeekdayFilter(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);
        insertTestSchedule(jdbcTemplate,medicId, TEST_TUESDAY, TEST_START_TIME_10, TEST_END_TIME_18);
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEDNESDAY, TEST_START_TIME_8, TEST_END_TIME_16);
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_18, TEST_END_TIME_20);

        // 2. Ejercitar la class under test
        List<Schedule> mondaySchedules = scheduleDao.findByMedicIdAndWeekday(medicId, TEST_WEEKDAY);

        // 3. Postcondiciones
        assertNotNull(mondaySchedules);
        assertEquals(2, mondaySchedules.size());
        assertTrue(mondaySchedules.stream().allMatch(s -> s.getWeekday().equals(TEST_WEEKDAY)));
        assertTrue(mondaySchedules.stream().allMatch(s -> s.getMedicId().equals(medicId)));
        assertEquals(TEST_START_TIME_9, mondaySchedules.get(0).getStartTime());
        assertEquals(TEST_START_TIME_18, mondaySchedules.get(1).getStartTime());
    }

    @Rollback
    @Test
    public void testHasTimeConflictWithMultipleSchedules(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_12);
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_14, TEST_END_TIME_17);
        insertTestSchedule(jdbcTemplate,medicId, TEST_TUESDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        boolean hasConflictMorning = scheduleDao.hasTimeConflict(medicId, TEST_WEEKDAY,
                TEST_START_TIME_10, TEST_END_TIME_11, null);

        // 3. Postcondiciones
        assertTrue(hasConflictMorning);
    }

    @Rollback
    @Test
    public void testMedicAvailabilityAcrossMultipleSchedules(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_12);
        insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_14, TEST_END_TIME_17);
        insertTestSchedule(jdbcTemplate,medicId, TEST_TUESDAY, TEST_START_TIME_10, TEST_END_TIME_15);

        // 2. Ejercitar la class under test
        boolean availableMondayMorning = scheduleDao.isMedicAvailableAt(medicId, TEST_WEEKDAY, TEST_START_TIME_10_30);

        // 3. Postcondiciones
        assertTrue(availableMondayMorning);
    }

    @Rollback
    @Test
    public void testCanMedicAccessScheduleByUsernameTrue(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        String medicEmail = jdbcTemplate.queryForObject(
                "SELECT u.email FROM users u JOIN medics m ON m.user_id = u.id WHERE m.id = ?",
                String.class, medicId.toString());
        UUID scheduleId = insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        boolean canAccess = scheduleDao.canMedicAccessScheduleByUsername(medicEmail, scheduleId);

        //3. Postcondiciones
        assertTrue(canAccess);
    }

    private void assertStoredSchedule(UUID scheduleId, UUID medicId, DayOfWeek weekday, LocalTime start, LocalTime end) {
        TestUtils.assertRowCount(jdbcTemplate, 1, "schedules",
                "id = ? AND medic_id = ? AND weekday = ? AND start_time = ? AND end_time = ?",
                scheduleId, medicId, weekday.name(), Time.valueOf(start), Time.valueOf(end));
    }

    @Rollback
    @Test
    public void testCanMedicAccessScheduleByUsernameFalse(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID scheduleId = insertTestSchedule(jdbcTemplate,medicId, TEST_WEEKDAY, TEST_START_TIME_9, TEST_END_TIME_17);

        // 2. Ejercitar la class under test
        boolean canAccess = scheduleDao.canMedicAccessScheduleByUsername("hola@ejemplo.com", scheduleId);

        //3. Postcondiciones
        assertFalse(canAccess);
    }

}
