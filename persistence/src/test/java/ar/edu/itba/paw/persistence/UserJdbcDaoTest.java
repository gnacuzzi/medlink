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
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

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

    private static final String  PATIENT_EMAIL     = "marie@example.com";
    private static final String  MEDIC_EMAIL     = "albert@example.com";
    
    private static final String  TEST_ID_NUMBER_1 = "DNI1111111";
    private static final String  TEST_ID_NUMBER_2 = "DNI2222222";
    private static final String  TEST_ID_NUMBER_3 = "DNI3333333";
    private static final String  TEST_ID_NUMBER_3_ALT = "DNI1111112";
    
    private static final String  TEST_FIRST_NAME_1 = "John";
    private static final String  TEST_FIRST_NAME_2 = "Jane";
    private static final String  TEST_FIRST_NAME_3 = "Bob";
    
    private static final String  TEST_LAST_NAME_1 = "Doe";
    private static final String  TEST_LAST_NAME_2 = "Smith";
    private static final String  TEST_LAST_NAME_3 = "Johnson";
    
    private static final String  TEST_EMAIL_1 = "john@example.com";
    private static final String  TEST_EMAIL_2 = "jane@example.com";
    private static final String  TEST_EMAIL_3 = "bob@example.com";
    
    private static final String  TEST_MOBILE_1 = "+54-11-1111-1111";
    private static final String  TEST_MOBILE_2 = "+54-11-2222-2222";
    private static final String  TEST_MOBILE_3 = "+54-11-3333-3333";
    private static final String  TEST_MOBILE_2_ALT = "+54-11-1111-1121";


    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserDao userDao;

    @Autowired
    private DataSource ds;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }


    private String getUserIdByEmail(String email) {
        return jdbcTemplate.queryForObject(
            "SELECT id FROM users WHERE email = ?",
            String.class,
            email
        );
    }

    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones

        // 2. Ejercitar la class under class
        User user = userDao.create(new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es_AR"));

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
        insertTestUser(jdbcTemplate);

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
        insertTestUser(jdbcTemplate);

        // 2) Ejercitar
        User user = userDao.findAll(EMAIL+"invalid email!", null, null).stream().findFirst().orElse(null);

        // 3) Postcondiciones
        Assert.assertNull(user);
    }


    @Rollback
    @Test
    public void testFindByIdNumber(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate);

        // 2. Ejercitar la class under test
        User user = userDao.findAll(null, ID_NUMBER, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(user);
        assertEquals(ID_NUMBER, user.getIdNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidIdNumber(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate);

        // 2. Ejercitar la class under test
        User user = userDao.findAll(null, ID_NUMBER+"invalid id number!", null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(user);
    }

    @Rollback
    @Test
    public void testFindByMobile() {
        // 1. Precondiciones
        insertTestUser(jdbcTemplate);

        // 2. Ejercitar la class under test
        User user = userDao.findAll(null, null, MOBILE).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(user);
        assertEquals(MOBILE, user.getMobile());
    }

    @Rollback
    @Test
    public void testFindByInvalidMobile(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate);

        // 2. Ejercitar la class under test
        User user = userDao.findAll(null, null, MOBILE+"invalid mobile!").stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(user);
    }

    @Rollback
    @Test
    public void testIsMedic(){
        // 1. Precondiciones
        insertTestMedic(jdbcTemplate);
        String medicUserId = getUserIdByEmail(MEDIC_EMAIL);

        // 2. Ejercitar la class under test
        boolean isMedic = userDao.isMedic(java.util.UUID.fromString(medicUserId));

        //3. Postcondiciones
        Assert.assertTrue(isMedic);
    }

    @Rollback
    @Test
    public void testNotIsMedic(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate);
        String medicUserId = getUserIdByEmail(EMAIL);

        // 2. Ejercitar la class under test
        boolean isMedic = userDao.isMedic(java.util.UUID.fromString(medicUserId));

        //3. Postcondiciones
        Assert.assertFalse(isMedic);
    }

    @Rollback
    @Test
    public void testIsPatient(){
        // 1. Precondiciones
        insertTestPatient(jdbcTemplate);
        String patientUserId = getUserIdByEmail(PATIENT_EMAIL);

        // 2. Ejercitar la class under test
        boolean isPatient = userDao.isPatient(java.util.UUID.fromString(patientUserId));

        //3. Postcondiciones
        Assert.assertTrue(isPatient);
    }

    @Rollback
    @Test
    public void testNotIsPatient(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate);
        String patientUserId = getUserIdByEmail(EMAIL);

        // 2. Ejercitar la class under test
        boolean isPatient = userDao.isPatient(java.util.UUID.fromString(patientUserId));

        //3. Postcondiciones
        Assert.assertFalse(isPatient);
    }


    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate);
        String userId = getUserIdByEmail(EMAIL);

        // 2. Ejercitar la class under test
        userDao.delete(java.util.UUID.fromString(userId));

        //3. Postcondiciones
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
    }

    @Rollback
    @Test
    public void testUpdatePasswordHash(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate);
        String userId = getUserIdByEmail(EMAIL);

        String newPasswordHash = "$2a$10$newHashExample";

        // 2. Ejercitar la class under test
        userDao.updatePasswordHash(java.util.UUID.fromString(userId), newPasswordHash);

        //3. Postcondiciones
        String updatedPasswordHash = jdbcTemplate.queryForObject(
            "SELECT password_hash FROM users WHERE id = ?",
            String.class,
            userId
        );
        assertEquals(newPasswordHash, updatedPasswordHash);
    }

    @Rollback
    @Test
    public void testUserFindByEmail(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate);

        // 2. Ejercitar la class under test
        User user = userDao.findByEmail(EMAIL);

        //3. Postcondiciones
        assertNotNull(user);
        assertEquals(EMAIL, user.getEmail());
        assertEquals(FIRST, user.getFirstName());
        assertEquals(LAST, user.getLastName());
    }

    @Rollback
    @Test
    public void testFindUsersWithMultipleFilters(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_2, TEST_FIRST_NAME_2, TEST_LAST_NAME_2, TEST_EMAIL_2, TEST_MOBILE_2);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_3, TEST_FIRST_NAME_3, TEST_LAST_NAME_3, TEST_EMAIL_3, TEST_MOBILE_3);

        // 2. Ejercitar la class under test
        var result = userDao.findAll(TEST_EMAIL_1, TEST_ID_NUMBER_1, TEST_MOBILE_1);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_EMAIL_1, result.get(0).getEmail());
        assertEquals(TEST_ID_NUMBER_1, result.get(0).getIdNumber());
        assertEquals(TEST_MOBILE_1, result.get(0).getMobile());
        assertEquals(TEST_FIRST_NAME_1, result.get(0).getFirstName());
    }

    @Rollback
    @Test
    public void testFindUsersByEmailAndIdNumber(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_2, TEST_FIRST_NAME_2, TEST_LAST_NAME_2, TEST_EMAIL_2, TEST_MOBILE_2);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_3_ALT, TEST_FIRST_NAME_3, TEST_LAST_NAME_3, TEST_EMAIL_3, TEST_MOBILE_3);

        // 2. Ejercitar la class under test
        var result = userDao.findAll(TEST_EMAIL_1, TEST_ID_NUMBER_1, null);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_EMAIL_1, result.get(0).getEmail());
        assertEquals(TEST_ID_NUMBER_1, result.get(0).getIdNumber());
        assertEquals(TEST_FIRST_NAME_1, result.get(0).getFirstName());
    }

    @Rollback
    @Test
    public void testFindUsersByIdNumberAndMobile(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_2, TEST_FIRST_NAME_2, TEST_LAST_NAME_2, TEST_EMAIL_2, TEST_MOBILE_2_ALT);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_3_ALT, TEST_FIRST_NAME_3, TEST_LAST_NAME_3, TEST_EMAIL_3, TEST_MOBILE_3);

        // 2. Ejercitar la class under test
        var result = userDao.findAll(null, TEST_ID_NUMBER_1, TEST_MOBILE_1);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_ID_NUMBER_1, result.get(0).getIdNumber());
        assertEquals(TEST_MOBILE_1, result.get(0).getMobile());
        assertEquals(TEST_FIRST_NAME_1, result.get(0).getFirstName());
    }

    @Rollback
    @Test
    public void testFindUsersWithNoFilters(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_2, TEST_FIRST_NAME_2, TEST_LAST_NAME_2, TEST_EMAIL_2, TEST_MOBILE_2);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_3, TEST_FIRST_NAME_3, TEST_LAST_NAME_3, TEST_EMAIL_3, TEST_MOBILE_3);

        // 2. Ejercitar la class under test
        var result = userDao.findAll(null, null, null);

        // 3. Postcondiciones 
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.stream().anyMatch(u -> TEST_FIRST_NAME_1.equals(u.getFirstName())));
        assertTrue(result.stream().anyMatch(u -> TEST_FIRST_NAME_2.equals(u.getFirstName())));
        assertTrue(result.stream().anyMatch(u -> TEST_FIRST_NAME_3.equals(u.getFirstName())));
    }

    @Rollback
    @Test
    public void testIsEmailTakenTrue(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_2, TEST_FIRST_NAME_2, TEST_LAST_NAME_2, TEST_EMAIL_2, TEST_MOBILE_2);
        
        String userId1 = getUserIdByEmail(TEST_EMAIL_1);

        // 2. Ejercitar la class under test
        boolean isEmailTaken = userDao.isEmailTaken(TEST_EMAIL_2, java.util.UUID.fromString(userId1));

        // 3. Postcondiciones
        assertTrue(isEmailTaken);
    }

    @Rollback
    @Test
    public void testIsEmailTakenFalse(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_2, TEST_FIRST_NAME_2, TEST_LAST_NAME_2, TEST_EMAIL_2, TEST_MOBILE_2);
        
        String userId1 = getUserIdByEmail(TEST_EMAIL_1);

        // 2. Ejercitar la class under test
        String availableEmail = "available@example.com";
        boolean isEmailTaken = userDao.isEmailTaken(availableEmail, java.util.UUID.fromString(userId1));

        // 3. Postcondiciones
        Assert.assertFalse(isEmailTaken);
    }

    @Rollback
    @Test
    public void testIsEmailTakenExcludingOwnUser(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);
        
        String userId1 = getUserIdByEmail(TEST_EMAIL_1);

        // 2. Ejercitar la class under test
        boolean isEmailTaken = userDao.isEmailTaken(TEST_EMAIL_1, java.util.UUID.fromString(userId1));

        // 3. Postcondiciones
        Assert.assertFalse(isEmailTaken);
    }

    @Rollback
    @Test
    public void testIsEmailTakenNullExcludeUser(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);

        // 2. Ejercitar la class under test
        boolean isEmailTaken = userDao.isEmailTaken(TEST_EMAIL_1, UUID.randomUUID());

        // 3. Postcondiciones
        assertTrue(isEmailTaken);
    }

    @Rollback
    @Test
    public void testIsMobileTakenTrue(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_2, TEST_FIRST_NAME_2, TEST_LAST_NAME_2, TEST_EMAIL_2, TEST_MOBILE_2);
        
        String userId1 = getUserIdByEmail(TEST_EMAIL_1);

        // 2. Ejercitar la class under test
        boolean isMobileTaken = userDao.isMobileTaken(TEST_MOBILE_2, java.util.UUID.fromString(userId1));

        // 3. Postcondiciones
        assertTrue(isMobileTaken);
    }

    @Rollback
    @Test
    public void testIsMobileTakenFalse(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_2, TEST_FIRST_NAME_2, TEST_LAST_NAME_2, TEST_EMAIL_2, TEST_MOBILE_2);
        
        String userId1 = getUserIdByEmail(TEST_EMAIL_1);

        // 2. Ejercitar la class under test
        String availableMobile = "+54-11-9999-9999";
        boolean isMobileTaken = userDao.isMobileTaken(availableMobile, java.util.UUID.fromString(userId1));

        // 3. Postcondiciones
        Assert.assertFalse(isMobileTaken);
    }

    @Rollback
    @Test
    public void testIsMobileTakenExcludingOwnUser(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);
        
        String userId1 = getUserIdByEmail(TEST_EMAIL_1);

        // 2. Ejercitar la class under test
        boolean isMobileTaken = userDao.isMobileTaken(TEST_MOBILE_1, java.util.UUID.fromString(userId1));

        // 3. Postcondiciones
        Assert.assertFalse(isMobileTaken);
    }

    @Rollback
    @Test
    public void testIsMobileTakenNullExcludeUser(){
        // 1. Precondiciones
        insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, TEST_FIRST_NAME_1, TEST_LAST_NAME_1, TEST_EMAIL_1, TEST_MOBILE_1);

        // 2. Ejercitar la class under test
        boolean isMobileTaken = userDao.isMobileTaken(TEST_MOBILE_1, UUID.randomUUID());

        // 3. Postcondiciones
        assertTrue(isMobileTaken);
    }

}
