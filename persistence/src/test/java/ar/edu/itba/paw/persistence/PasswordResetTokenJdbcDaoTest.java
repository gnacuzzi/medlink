package ar.edu.itba.paw.persistence;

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

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class PasswordResetTokenJdbcDaoTest {
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordResetTokenJdbcDao passwordResetTokenJdbcDao;

    @Autowired
    private DataSource ds;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    @Rollback
    public void testCreate(){
        // 1. Precondiciones - Insert user directly

        // 2. Ejercitar la class under test

        //3. Postcondiciones - Verify token was created in database
    }

    @Test
    @Rollback
    public void testFindValidByToken(){
        // 1. Precondiciones - Insert user and valid token directly

        // 2. Ejercitar la class under test

        //3. Postcondiciones
    }

    @Test
    @Rollback
    public void testFindValidByTokenNotFound(){
        // 1. Precondiciones - Insert user and expired token

        // 2. Ejercitar la class under test

        //3. Postcondiciones
    }

    @Test
    @Rollback
    public void testMarkUsed(){
        // 1. Precondiciones - Insert user and valid token directly

        // 2. Ejercitar la class under test

        //3. Postcondiciones - Token should no longer be valid for future use
    }

    @Test
    @Rollback
    public void testDeleteExpired(){
        // 1. Precondiciones - Insert multiple tokens with different states

        // 2. Ejercitar la class under test

        //3. Postcondiciones - Only valid unused token should remain
    }


}
