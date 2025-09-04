package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ExamLinkDao;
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
public class ExamLinkJdbcDaoTest {

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ExamLinkDao examLinkDao;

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
    public void testFindByLink(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Test
    public void testFindByExamId(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Test
    public void testFindByExpiresAtBefore(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }



}
