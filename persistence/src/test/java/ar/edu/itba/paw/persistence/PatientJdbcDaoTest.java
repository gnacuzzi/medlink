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
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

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

    private String insertTestUserAndPatient() {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);
        
        // First insert the user
        String userId = java.util.UUID.randomUUID().toString();
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (" +
                            " id, id_number, first_name, last_name, date_of_birth," +
                            " email, mobile, password_hash, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, userId);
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
        
        // Then insert the patient
        String patientId = java.util.UUID.randomUUID().toString();
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO patients (" +
                            " id, user_id, coverage_name, coverage_plan, affiliate_number, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, patientId);
            ps.setString(2, userId);
            ps.setString(3, COVERAGE_NAME);
            ps.setString(4, COVERAGE_PLAN);
            ps.setString(5, AFFILIATE_NUMBER);
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });
        
        return patientId;
    }

    private String getPatientIdByAffiliateNumber(String affiliateNumber) {
        return jdbcTemplate.queryForObject(
            "SELECT id FROM patients WHERE affiliate_number = ?",
            String.class,
            affiliateNumber
        );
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
        // 1. Precondiciones - Insert user directly with SQL
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);
        
        String userId = java.util.UUID.randomUUID().toString();
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (" +
                            " id, id_number, first_name, last_name, date_of_birth," +
                            " email, mobile, password_hash, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, userId);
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
        
        User user = new User();
        user.setId(java.util.UUID.fromString(userId));
        user.setIdNumber(ID_NUMBER);
        user.setFirstName(FIRST);
        user.setLastName(LAST);
        user.setDateOfBirth(DOB);
        user.setEmail(EMAIL);
        user.setMobile(MOBILE);
        user.setPasswordHash(PWD_HASH);

        // 2. Ejercitar la class under test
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
    public void testDelete(){
        // 1. Precondiciones - Insert test data directly
        String patientId = insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        patientDao.delete(java.util.UUID.fromString(patientId));

        //3. Postcondiciones
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "patients"));
    }

    @Rollback
    @Test
    public void testFindByAffiliateNumber(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, AFFILIATE_NUMBER, null, null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidAffiliateNumber(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, AFFILIATE_NUMBER+"invalid!", null, null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByIdNumber(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, ID_NUMBER, null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(ID_NUMBER, patient.getUser().getIdNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidIdNumber(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, ID_NUMBER+"invalid!", null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByCoverageName(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, null, COVERAGE_NAME, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
    }

    @Rollback
    @Test
    public void testFindByInvalidCoverageName(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, null, COVERAGE_NAME+"invalid!", null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByUserId(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();
        String userId = getUserIdByEmail(EMAIL);

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findByUserId(java.util.UUID.fromString(userId));

        // 3. Postcondiciones
        assertNotNull(patient);
        assertEquals(java.util.UUID.fromString(userId), patient.getUser().getId());
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidUserId(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();
        java.util.UUID invalidUserId = java.util.UUID.randomUUID();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findByUserId(invalidUserId);

        // 3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones - Insert test data directly
        String patientId = insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findById(java.util.UUID.fromString(patientId));

        // 3. Postcondiciones
        assertNotNull(patient);
        assertEquals(java.util.UUID.fromString(patientId), patient.getId());
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
    }

    @Rollback
    @Test
    public void testFindByInvalidId(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();
        java.util.UUID invalidId = java.util.UUID.randomUUID();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findById(invalidId);

        // 3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByEmail(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findByEmail(EMAIL);

        // 3. Postcondiciones
        assertNotNull(patient);
        assertEquals(EMAIL, patient.getUser().getEmail());
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
    }

    @Rollback
    @Test
    public void testFindByInvalidEmail(){
        // 1. Precondiciones - Insert test data directly
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findByEmail("invalid@email.com");

        // 3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones - Insert test data directly
        String patientId = insertTestUserAndPatient();
        Patient patient = patientDao.findById(java.util.UUID.fromString(patientId));

        // 2. Ejercitar la class under test
        final String newCoverageName = "NewHealth";
        final String newCoveragePlan = "Standard";
        final String newAffiliateNumber = "NEW123456";

        patient.setCoverageName(newCoverageName);
        patient.setCoveragePlan(newCoveragePlan);
        patient.setAffiliateNumber(newAffiliateNumber);

        Patient updatedPatient = patientDao.update(patient);

        // 3. Postcondiciones
        assertNotNull(updatedPatient);
        assertEquals(patient.getId(), updatedPatient.getId());
        assertEquals(newCoverageName, updatedPatient.getCoverageName());
        assertEquals(newCoveragePlan, updatedPatient.getCoveragePlan());
        assertEquals(newAffiliateNumber, updatedPatient.getAffiliateNumber());
    }

}
