package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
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
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.Assert.assertNotNull;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class AppointmentJdbcDaoTest {

    private static final String  ID_NUMBER = "DNI1234567";
    private static final String  FIRST     = "Ada";
    private static final String  LAST      = "Lovelace";
    private static final LocalDate DOB     = LocalDate.of(1990, 1, 1);
    private static final String  EMAIL     = "ada@example.com";
    private static final String  MOBILE    = "+54-11-5555-0000";
    private static final String  PWD_HASH  = "$2a$10$hashDeEjemplo";
    private static final String AFFILIATE_NUMBER = "AFF123456";
    private static final String COVERAGE_NAME = "HealthPlus";
    private static final String COVERAGE_PLAN = "Premium";
    private static final String LICENSE_NUMBER = "MED123456";
    private static final String SPECIALTY = "Cardiology";
    private static final String REASON = "Reason";

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AppointmentJdbcDao appointmentJdbcDao;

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
        Patient patient = new Patient(user, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);

        // 2. Ejercitar la class under class
        Appointment appointment = appointmentJdbcDao.create(medic.getId(), patient.getId(), LocalDateTime.now().plusDays(1), REASON);

        //3. Postcondiciones
        assertNotNull(appointment);
    }

    @Rollback
    @Test
    public void testHasConflictingAppointment(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Patient patient = new Patient(user, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        appointmentJdbcDao.create(medic.getId(), patient.getId(), appointmentAt, REASON);

        // 2. Ejercitar la class under test
        boolean hasConflict = appointmentJdbcDao.hasConflictingAppointment(medic.getId(), appointmentAt, null);

        //3. Postcondiciones
        assert(hasConflict);
    }

    @Rollback
    @Test
    public void testHasConflictingAppointmentExcludingItself(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Patient patient = new Patient(user, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        Appointment appointment = appointmentJdbcDao.create(medic.getId(), patient.getId(), appointmentAt, REASON);

        // 2. Ejercitar la class under test
        boolean hasConflictExcludingItself = appointmentJdbcDao.hasConflictingAppointment(medic.getId(), appointmentAt, appointment.getId());

        //3. Postcondiciones
        assert(!hasConflictExcludingItself);
    }


}
