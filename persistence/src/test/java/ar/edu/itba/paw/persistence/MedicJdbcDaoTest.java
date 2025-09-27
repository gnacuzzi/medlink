package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.Medic;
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
public class MedicJdbcDaoTest {

    private static final String  ID_NUMBER = "DNI1234567";
    private static final String  FIRST     = "Ada";
    private static final String  LAST      = "Lovelace";
    private static final LocalDate DOB     = LocalDate.of(1990, 1, 1);
    private static final String  EMAIL     = "ada@example.com";
    private static final String  MOBILE    = "+54-11-5555-0000";
    private static final String  PWD_HASH  = "$2a$10$hashDeEjemplo";
    private static final String LICENSE_NUMBER = "MED123456";
    private static final String SPECIALTY = "Cardiology";


    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MedicDao medicDao;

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
        Medic medic = medicDao.create(new Medic(user, LICENSE_NUMBER, SPECIALTY));

        //3. Postcondiciones
        assertNotNull(medic);
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "medics"));
        assertEquals(user.getId(), medic.getUser().getId());
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testFindBySpecialty(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        medicDao.create(new Medic(user, LICENSE_NUMBER, SPECIALTY));

        // 2. Ejercitar la class under class
        Medic medic = medicDao.findAll(null, SPECIALTY, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(medic);
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testFindByInvalidSpecialty(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        medicDao.create(new Medic(user, LICENSE_NUMBER, SPECIALTY));

        // 2. Ejercitar la class under class
        Medic medic = medicDao.findAll(null, SPECIALTY+"invalid!", null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(medic);
    }

    @Rollback
    @Test
    public void testFindByLicenseNumber(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        medicDao.create(new Medic(user, LICENSE_NUMBER, SPECIALTY));

        // 2. Ejercitar la class under class
        Medic medic = medicDao.findAll(null, null, LICENSE_NUMBER).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(medic);
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidLicenseNumber(){
        // 1. Precondiciones
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));
        medicDao.create(new Medic(user, LICENSE_NUMBER, SPECIALTY));

        // 2. Ejercitar la class under class
        Medic medic = medicDao.findAll(null, null, LICENSE_NUMBER+"invalid!").stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(medic);
    }


}
