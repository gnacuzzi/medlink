package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.sql.DataSource;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
public class MedicJdbcDaoTest {


    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MedicDao medicDao;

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
    public void testFindByUserId(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Test
    public void testFindBySpecialty(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Test
    public void testFindByLicenseNumber(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }


}
