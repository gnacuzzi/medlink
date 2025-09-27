package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.time.LocalDate;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class PatientJdbcDaoTest {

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

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PatientDao patientDao;

    @Autowired
    private UserDao userDao;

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
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));

        // 2. Ejercitar la class under class
        Patient patient = patientDao.create(new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER));

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "patients"));
        assertEquals(user.getId(), patient.getUser().getId());
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
        assertEquals(COVERAGE_PLAN, patient.getCoveragePlan());
    }

    @Rollback
    @Test
    public void testFindByAffiliateNumber(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        patientDao.create(new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER));

        // 2. Ejercitar la class under class
        Patient patient = patientDao.findAll(null, AFFILIATE_NUMBER, null, null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidAffiliateNumber(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        patientDao.create(new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER));

        // 2. Ejercitar la class under class
        Patient patient = patientDao.findAll(null, AFFILIATE_NUMBER+"invalid!", null, null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByIdNumber(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        patientDao.create(new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER));

        // 2. Ejercitar la class under class
        Patient patient = patientDao.findAll(null, null, ID_NUMBER, null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(ID_NUMBER, patient.getUser().getIdNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidIdNumber(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        patientDao.create(new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER));

        // 2. Ejercitar la class under class
        Patient patient = patientDao.findAll(null, null, ID_NUMBER+"invalid!", null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByCoverageName(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        patientDao.create(new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER));

        // 2. Ejercitar la class under class
        Patient patient = patientDao.findAll(null, null, null, COVERAGE_NAME, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
    }

    @Rollback
    @Test
    public void testFindByInvalidCoverageName(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        patientDao.create(new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER));

        // 2. Ejercitar la class under class
        Patient patient = patientDao.findAll(null, null, null, COVERAGE_NAME+"invalid!", null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByMedicEmail(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        patientDao.create(new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER));

        // 2. Ejercitar la class under class
        Patient patient = patientDao.findAll(null, null, null, null, EMAIL).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(EMAIL, patient.getUser().getEmail());
    }

    @Rollback
    @Test
    public void testFindByInvalidMedicEmail(){
        //todo: revisar este test porque falla
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        patientDao.create(new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER));

        // 2. Ejercitar la class under class
        Patient patient = patientDao.findAll(null, null, null, null, EMAIL+"invalid!").stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

}
