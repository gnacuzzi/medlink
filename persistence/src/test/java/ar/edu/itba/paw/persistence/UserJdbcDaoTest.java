package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.sql.DataSource;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.springframework.test.util.AssertionErrors.assertNotNull;
import static org.springframework.test.util.AssertionErrors.assertNull;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
public class UserJdbcDaoTest {

    private static final String TABLE = "users";

    private static final UUID    USER_ID   = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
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


    @Test
    public void testCreate(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Test
    public void testUpdate(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Test
    public void testDelete(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Test
    public void testFindById(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Test
    public void testFindByEmail(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Test
    public void testFindByIdNumber(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Test
    public void testFindByMobile() {
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

}
