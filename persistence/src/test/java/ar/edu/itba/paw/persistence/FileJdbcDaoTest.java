package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.UserDao;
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

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class FileJdbcDaoTest {

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private FileDao fileDao;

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

        //3. Postcondiciones
    }

    @Rollback
    @Test
    public void testCreateFolder(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class

        //3. Postcondiciones
    }

}
