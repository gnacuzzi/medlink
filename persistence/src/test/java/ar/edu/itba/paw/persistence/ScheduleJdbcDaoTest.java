package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.User;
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
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class ScheduleJdbcDaoTest {
    //todo: revisar porque fallan los tipos de datos

    private static final String  ID_NUMBER = "DNI1234567";
    private static final String  FIRST     = "Dr. John";
    private static final String  LAST      = "Doe";
    private static final LocalDate DOB     = LocalDate.of(1980, 1, 1);
    private static final String  EMAIL     = "john.doe@example.com";
    private static final String  MOBILE    = "+54-11-5555-0000";
    private static final String  PWD_HASH  = "$2a$10$hashDeEjemplo";
    private static final String LICENSE_NUMBER = "MED123456";
    private static final String SPECIALTY = "Cardiology";
    private static final DayOfWeek WEEKDAY = DayOfWeek.MONDAY;
    private static final LocalTime START_TIME = LocalTime.of(9, 0);
    private static final LocalTime END_TIME = LocalTime.of(17, 0);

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
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);

        // 2. Ejercitar la class under test
        Schedule schedule = scheduleJdbcDao.create(medic.getId(), WEEKDAY, START_TIME, END_TIME);

        //3. Postcondiciones
        assertNotNull(schedule);
        assertEquals(medic.getId(), schedule.getMedicId());
        assertEquals(WEEKDAY, schedule.getWeekday());
        assertEquals(START_TIME, schedule.getStartTime());
        assertEquals(END_TIME, schedule.getEndTime());
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        Schedule createdSchedule = scheduleJdbcDao.create(medic.getId(), WEEKDAY, START_TIME, END_TIME);

        // 2. Ejercitar la class under test
        Schedule foundSchedule = scheduleJdbcDao.findById(createdSchedule.getId());

        //3. Postcondiciones
        assertNotNull(foundSchedule);
        assertEquals(createdSchedule.getId(), foundSchedule.getId());
        assertEquals(medic.getId(), foundSchedule.getMedicId());
        assertEquals(WEEKDAY, foundSchedule.getWeekday());
    }

    @Rollback
    @Test
    public void testFindByMedicId(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        scheduleJdbcDao.create(medic.getId(), DayOfWeek.MONDAY, START_TIME, END_TIME);
        scheduleJdbcDao.create(medic.getId(), DayOfWeek.TUESDAY, START_TIME, END_TIME);

        // 2. Ejercitar la class under test
        List<Schedule> schedules = scheduleJdbcDao.findByMedicId(medic.getId());

        //3. Postcondiciones
        assertNotNull(schedules);
        assertEquals(2, schedules.size());
        assertTrue(schedules.stream().allMatch(s -> s.getMedicId().equals(medic.getId())));
    }

    @Rollback
    @Test
    public void testFindByMedicIdAndWeekday(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        scheduleJdbcDao.create(medic.getId(), DayOfWeek.MONDAY, START_TIME, END_TIME);
        scheduleJdbcDao.create(medic.getId(), DayOfWeek.TUESDAY, START_TIME, END_TIME);

        // 2. Ejercitar la class under test
        List<Schedule> mondaySchedules = scheduleJdbcDao.findByMedicIdAndWeekday(medic.getId(), DayOfWeek.MONDAY);

        //3. Postcondiciones
        assertNotNull(mondaySchedules);
        assertEquals(1, mondaySchedules.size());
        assertEquals(DayOfWeek.MONDAY, mondaySchedules.get(0).getWeekday());
        assertEquals(medic.getId(), mondaySchedules.get(0).getMedicId());
    }

    @Rollback
    @Test
    public void testHasTimeConflict(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        scheduleJdbcDao.create(medic.getId(), WEEKDAY, START_TIME, END_TIME);

        // 2. Ejercitar la class under test
        boolean hasConflict = scheduleJdbcDao.hasTimeConflict(medic.getId(), WEEKDAY, 
                LocalTime.of(10, 0), LocalTime.of(12, 0), null);

        //3. Postcondiciones
        assertTrue(hasConflict);
    }

    @Rollback
    @Test
    public void testHasTimeConflictExcludingItself(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        Schedule schedule = scheduleJdbcDao.create(medic.getId(), WEEKDAY, START_TIME, END_TIME);

        // 2. Ejercitar la class under test
        boolean hasConflictExcludingItself = scheduleJdbcDao.hasTimeConflict(medic.getId(), WEEKDAY, 
                START_TIME, END_TIME, schedule.getId());

        //3. Postcondiciones
        assertFalse(hasConflictExcludingItself);
    }

    @Rollback
    @Test
    public void testIsMedicAvailableAt(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        scheduleJdbcDao.create(medic.getId(), WEEKDAY, START_TIME, END_TIME);

        // 2. Ejercitar la class under test
        boolean isAvailable = scheduleJdbcDao.isMedicAvailableAt(medic.getId(), WEEKDAY, LocalTime.of(10, 0));

        //3. Postcondiciones
        assertTrue(isAvailable);
    }

    @Rollback
    @Test
    public void testIsMedicNotAvailableAt(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        scheduleJdbcDao.create(medic.getId(), WEEKDAY, START_TIME, END_TIME);

        // 2. Ejercitar la class under test
        boolean isAvailable = scheduleJdbcDao.isMedicAvailableAt(medic.getId(), WEEKDAY, LocalTime.of(18, 0));

        //3. Postcondiciones
        assertFalse(isAvailable);
    }


}
