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
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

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

    // Patient test data
    private static final String  PATIENT_ID_NUMBER = "DNI2345678";
    private static final String  PATIENT_FIRST     = "Marie";
    private static final String  PATIENT_LAST      = "Curie";
    private static final String  PATIENT_EMAIL     = "marie@example.com";
    private static final String  PATIENT_MOBILE    = "+54-11-5555-0001";
    private static final String  COVERAGE_NAME     = "OSDE";
    private static final String  COVERAGE_PLAN     = "Plan 210";
    private static final String  AFFILIATE_NUMBER  = "123456";

    // Medic test data
    private static final String  MEDIC_ID_NUMBER = "DNI3456789";
    private static final String  MEDIC_FIRST     = "Albert";
    private static final String  MEDIC_LAST      = "Einstein";
    private static final String  MEDIC_EMAIL     = "albert@example.com";
    private static final String  MEDIC_MOBILE    = "+54-11-5555-0002";
    private static final String  LICENSE_NUMBER  = "LIC123456";
    private static final String  SPECIALTY       = "Cardiology";


    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserDao userDao;

    @Autowired
    private DataSource ds;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    private void insertTestUser() {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());

        // Si DOB es LocalDate:
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (" +
                            " id, id_number, first_name, last_name, date_of_birth," +
                            " email, mobile, password_hash, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, java.util.UUID.randomUUID().toString());
            ps.setString(2, ID_NUMBER);
            ps.setString(3, FIRST);
            ps.setString(4, LAST);
            ps.setDate(5, dobSql);
            ps.setString(6, EMAIL);
            ps.setString(7, MOBILE);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            return ps;
        });
    }

    private void insertTestPatient(){
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);
        
        // First insert the user
        String patientUserId = java.util.UUID.randomUUID().toString();
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (" +
                            " id, id_number, first_name, last_name, date_of_birth," +
                            " email, mobile, password_hash, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, patientUserId);
            ps.setString(2, PATIENT_ID_NUMBER);
            ps.setString(3, PATIENT_FIRST);
            ps.setString(4, PATIENT_LAST);
            ps.setDate(5, dobSql);
            ps.setString(6, PATIENT_EMAIL);
            ps.setString(7, PATIENT_MOBILE);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            return ps;
        });
        
        // Then insert the patient
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO patients (" +
                            " id, user_id, coverage_name, coverage_plan, affiliate_number, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, java.util.UUID.randomUUID().toString());
            ps.setString(2, patientUserId);
            ps.setString(3, COVERAGE_NAME);
            ps.setString(4, COVERAGE_PLAN);
            ps.setString(5, AFFILIATE_NUMBER);
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });
    }

    private void insertTestMedic(){
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);
        
        // First insert the user
        String medicUserId = java.util.UUID.randomUUID().toString();
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (" +
                            " id, id_number, first_name, last_name, date_of_birth," +
                            " email, mobile, password_hash, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, medicUserId);
            ps.setString(2, MEDIC_ID_NUMBER);
            ps.setString(3, MEDIC_FIRST);
            ps.setString(4, MEDIC_LAST);
            ps.setDate(5, dobSql);
            ps.setString(6, MEDIC_EMAIL);
            ps.setString(7, MEDIC_MOBILE);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            return ps;
        });
        
        // Then insert the medic
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO medics (" +
                            " id, user_id, license_number, specialty, appointment_duration, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, java.util.UUID.randomUUID().toString());
            ps.setString(2, medicUserId);
            ps.setString(3, LICENSE_NUMBER);
            ps.setString(4, SPECIALTY);
            ps.setTime(5, java.sql.Time.valueOf("00:30:00")); // 30 minutes default
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });
    }

    private String getUserIdByEmail(String email) {
        return jdbcTemplate.queryForObject(
            "SELECT id FROM users WHERE email = ?",
            String.class,
            email
        );
    }

    private String getUserIdByIdNumber(String idNumber) {
        return jdbcTemplate.queryForObject(
            "SELECT id FROM users WHERE id_number = ?",
            String.class,
            idNumber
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
        // 1) Precondiciones - Insert test data directly
        insertTestUser();

        // 2) Ejercitar
        User user = userDao.findAll(EMAIL, null, null).stream().findFirst().orElse(null);

        // 3) Postcondiciones
        assertNotNull(user);
        assertEquals(EMAIL, user.getEmail());
    }

    @Rollback
    @Test
    public void testFindByInvalidEmail(){
        // 1) Precondiciones - Insert test data directly
        insertTestUser();

        // 2) Ejercitar
        User user = userDao.findAll(EMAIL+"invalid email!", null, null).stream().findFirst().orElse(null);

        // 3) Postcondiciones
        Assert.assertNull(user);
    }


    @Rollback
    @Test
    public void testFindByIdNumber(){
        // 1. Precondiciones - Insert test data directly
        insertTestUser();

        // 2. Ejercitar la class under test
        User user = userDao.findAll(null, ID_NUMBER, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(user);
        assertEquals(ID_NUMBER, user.getIdNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidIdNumber(){
        // 1. Precondiciones - Insert test data directly
        insertTestUser();

        // 2. Ejercitar la class under test
        User user = userDao.findAll(null, ID_NUMBER+"invalid id number!", null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(user);
    }

    @Rollback
    @Test
    public void testFindByMobile() {
        // 1. Precondiciones - Insert test data directly
        insertTestUser();

        // 2. Ejercitar la class under test
        User user = userDao.findAll(null, null, MOBILE).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(user);
        assertEquals(MOBILE, user.getMobile());
    }

    @Rollback
    @Test
    public void testFindByInvalidMobile(){
        // 1. Precondiciones - Insert test data directly
        insertTestUser();

        // 2. Ejercitar la class under test
        User user = userDao.findAll(null, null, MOBILE+"invalid mobile!").stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(user);
    }

    @Rollback
    @Test
    public void testIsMedic(){
        // 1. Precondiciones - Insert test medic
        insertTestMedic();
        String medicUserId = getUserIdByEmail(MEDIC_EMAIL);

        // 2. Ejercitar la class under test
        boolean isMedic = userDao.isMedic(java.util.UUID.fromString(medicUserId));

        //3. Postcondiciones
        Assert.assertTrue(isMedic);
    }

    @Rollback
    @Test
    public void testNotIsMedic(){
        // 1. Precondiciones - Insert test medic
        insertTestUser();
        String medicUserId = getUserIdByEmail(EMAIL);

        // 2. Ejercitar la class under test
        boolean isMedic = userDao.isMedic(java.util.UUID.fromString(medicUserId));

        //3. Postcondiciones
        Assert.assertFalse(isMedic);
    }

    @Rollback
    @Test
    public void testIsPatient(){
        // 1. Precondiciones - Insert test patient
        insertTestPatient();
        String patientUserId = getUserIdByEmail(PATIENT_EMAIL);

        // 2. Ejercitar la class under test
        boolean isPatient = userDao.isPatient(java.util.UUID.fromString(patientUserId));

        //3. Postcondiciones
        Assert.assertTrue(isPatient);
    }

    @Rollback
    @Test
    public void testNotIsPatient(){
        // 1. Precondiciones - Insert test patient
        insertTestUser();
        String patientUserId = getUserIdByEmail(EMAIL);

        // 2. Ejercitar la class under test
        boolean isPatient = userDao.isPatient(java.util.UUID.fromString(patientUserId));

        //3. Postcondiciones
        Assert.assertFalse(isPatient);
    }


    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones - Insert test data directly
        insertTestUser();
        String userId = getUserIdByEmail(EMAIL);

        // 2. Ejercitar la class under test
        userDao.delete(java.util.UUID.fromString(userId));

        //3. Postcondiciones
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
    }

    @Rollback
    @Test
    public void testUpdatePasswordHash(){
        // 1. Precondiciones - Insert test data directly
        insertTestUser();
        String userId = getUserIdByEmail(EMAIL);

        String newPasswordHash = "$2a$10$newHashExample";

        // 2. Ejercitar la class under test
        userDao.updatePasswordHash(java.util.UUID.fromString(userId), newPasswordHash);

        //3. Postcondiciones - Verify using direct SQL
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
        // 1. Precondiciones - Insert test data directly
        insertTestUser();

        // 2. Ejercitar la class under test
        User user = userDao.findByEmail(EMAIL);

        //3. Postcondiciones
        assertNotNull(user);
        assertEquals(EMAIL, user.getEmail());
        assertEquals(FIRST, user.getFirstName());
        assertEquals(LAST, user.getLastName());
    }


}
