package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.UserDao;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class UserJdbcDaoTest {

    private static final String  ID_NUMBER = "DNI1234567";
    private static final String  FIRST     = "Ada";
    private static final String  LAST      = "Lovelace";
    private static final LocalDate DOB     = LocalDate.of(1990, 1, 1);
    private static final String  EMAIL     = "ada@example.com";
    private static final String  MOBILE    = "+54-11-5555-0000";
    private static final String  PWD_HASH  = "$2a$10$hashDeEjemplo";


    private JdbcTemplate jdbcTemplate;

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

        // 2. Ejercitar la class under class
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));

        //3. Postcondiciones
        assertNotNull(user);
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
        assertEquals(ID_NUMBER, user.getIdNumber());
        assertEquals(FIRST, user.getFirstName());
        assertEquals(LAST, user.getLastName());
        assertEquals(DOB, user.getDateOfBirth());
        assertEquals(EMAIL, user.getEmail());
        assertEquals(MOBILE, user.getMobile());
    }

    @Rollback
    @Test
    public void testFindByEmail() {
        // 1) Precondiciones
        //TODO: corregir todos los tests porque esto esta mal, deberia ser un insert porque
        // el create no es lo que se esta probando
        //dijo mejor tener un sql con los insert
        userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));

        // 2) Ejercitar
        User user = userDao.findAll(EMAIL, null, null).stream().findFirst().orElse(null);

        // 3) Postcondiciones
        assertNotNull(user);
        assertEquals(EMAIL, user.getEmail());
    }

    @Rollback
    @Test
    public void testFindByInvalidEmail(){
        // 1) Precondiciones
        userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));

        // 2) Ejercitar
        User user = userDao.findAll(EMAIL+"invalid email!", null, null).stream().findFirst().orElse(null);

        // 3) Postcondiciones
        Assert.assertNull(user);
    }


    @Rollback
    @Test
    public void testFindByIdNumber(){
        // 1. Precondiciones
        userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));

        // 2. Ejercitar la class under class
        User user = userDao.findAll(null, ID_NUMBER, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(user);
        assertEquals(ID_NUMBER, user.getIdNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidIdNumber(){
        // 1. Precondiciones
        userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));

        // 2. Ejercitar la class under class
        User user = userDao.findAll(null, ID_NUMBER+"invalid id number!", null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(user);
    }

    @Rollback
    @Test
    public void testFindByMobile() {
        // 1. Precondiciones
        userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));

        // 2. Ejercitar la class under class
        User user = userDao.findAll(null, null, MOBILE).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(user);
        assertEquals(MOBILE, user.getMobile());
    }

    @Rollback
    @Test
    public void testFindByInvalidMobile(){
        // 1. Precondiciones
        userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH));

        // 2. Ejercitar la class under class
        User user = userDao.findAll(null, null, MOBILE+"invalid mobile!").stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(user);
    }

}
