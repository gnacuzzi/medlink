package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PaginatedResult;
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
import java.util.UUID;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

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
        // 1. Precondiciones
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
        // 1. Precondiciones
        String patientId = insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        patientDao.delete(java.util.UUID.fromString(patientId));

        //3. Postcondiciones
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "patients"));
    }

    @Rollback
    @Test
    public void testFindByAffiliateNumber(){
        // 1. Precondiciones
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
        // 1. Precondiciones
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, AFFILIATE_NUMBER+"invalid!", null, null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByIdNumber(){
        // 1. Precondiciones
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
        // 1. Precondiciones
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, ID_NUMBER+"invalid!", null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByCoverageName(){
        // 1. Precondiciones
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
        // 1. Precondiciones
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, null, COVERAGE_NAME+"invalid!", null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByUserId(){
        // 1. Precondiciones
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
        // 1. Precondiciones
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
        // 1. Precondiciones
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
        // 1. Precondiciones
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
        // 1. Precondiciones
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
        // 1. Precondiciones
        insertTestUserAndPatient();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findByEmail("invalid@email.com");

        // 3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones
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

    private UUID insertTestUser(String idNumber, String email, String mobile) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);
        UUID userId = java.util.UUID.randomUUID();
        
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (" +
                            " id, id_number, first_name, last_name, date_of_birth," +
                            " email, mobile, password_hash, created_at, updated_at, locale" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, userId.toString());
            ps.setString(2, idNumber);
            ps.setString(3, FIRST);
            ps.setString(4, LAST);
            ps.setDate(5, dobSql);
            ps.setString(6, email);
            ps.setString(7, mobile);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            ps.setString(11, "es_AR");
            return ps;
        });
        
        return userId;
    }
    
    private UUID insertTestPatient(UUID userId, String affiliateNumber, String coverageName, String coveragePlan) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        UUID patientId = java.util.UUID.randomUUID();
        
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO patients (" +
                            " id, user_id, coverage_name, coverage_plan, affiliate_number, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, patientId.toString());
            ps.setString(2, userId.toString());
            ps.setString(3, coverageName);
            ps.setString(4, coveragePlan);
            ps.setString(5, affiliateNumber);
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });
        
        return patientId;
    }

    @Rollback
    @Test
    public void testFindPatientsWithMultipleFilters(){
        // 1. Precondiciones
        UUID userId1 = insertTestUser("DNI1111111", "patient1@example.com", "+54-11-1111-1111");
        UUID userId2 = insertTestUser("DNI2222222", "patient2@example.com", "+54-11-2222-2222");
        UUID userId3 = insertTestUser("DNI3333333", "patient3@example.com", "+54-11-3333-3333");
        
        UUID patientId1 = insertTestPatient(userId1, "AFF111111", "OSDE", "Plan 210");
        UUID patientId2 = insertTestPatient(userId2, "AFF222222", "Swiss Medical", "Plan SMG");
        UUID patientId3 = insertTestPatient(userId3, "AFF333333", "OSDE", "Plan 410");

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> result = patientDao.findAllPaginated(userId1, "AFF111111", "DNI1111111", "OSDE", null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals(1, result.getTotalItems());
        assertEquals(patientId1, result.getItems().get(0).getId());
        assertEquals("AFF111111", result.getItems().get(0).getAffiliateNumber());
        assertEquals("OSDE", result.getItems().get(0).getCoverageName());
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones
        for (int i = 1; i <= 5; i++) {
            UUID userId = insertTestUser("DNI000000" + i, "patient" + i + "@example.com", "+54-11-0000-000" + i);
            insertTestPatient(userId, "AFF00000" + i, "Coverage" + i, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page1 = patientDao.findAllPaginated(null, null, null, null, null, 1, 2);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(2, page1.getItems().size());
        assertEquals(5, page1.getTotalItems());
        assertEquals(3, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
    }

    @Rollback
    @Test
    public void testPaginationPage2(){
        // 1. Precondiciones
        for (int i = 1; i <= 5; i++) {
            UUID userId = insertTestUser("DNI000000" + i, "patient" + i + "@example.com", "+54-11-0000-000" + i);
            insertTestPatient(userId, "AFF00000" + i, "Coverage" + i, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page2 = patientDao.findAllPaginated(null, null, null, null, null, 2, 2);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(2, page2.getItems().size());
        assertEquals(5, page2.getTotalItems());
        assertEquals(3, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
    }

    @Rollback
    @Test
    public void testPaginationPage3LastPage(){
        // 1. Precondiciones
        for (int i = 1; i <= 5; i++) {
            UUID userId = insertTestUser("DNI000000" + i, "patient" + i + "@example.com", "+54-11-0000-000" + i);
            insertTestPatient(userId, "AFF00000" + i, "Coverage" + i, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page3 = patientDao.findAllPaginated(null, null, null, null, null, 3, 2);

        // 3. Postcondiciones
        assertNotNull(page3);
        assertEquals(1, page3.getItems().size());
        assertEquals(5, page3.getTotalItems());
        assertEquals(3, page3.getTotalPages());
        assertEquals(3, page3.getCurrentPage());
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage1(){
        // 1. Precondiciones
        for (int i = 1; i <= 7; i++) {
            UUID userId = insertTestUser("DNI000000" + i, "patient" + i + "@example.com", "+54-11-0000-000" + i);
            String coverageName = (i <= 5) ? "OSDE" : "Swiss Medical"; // 5 OSDE, 2 Swiss Medical
            insertTestPatient(userId, "AFF00000" + i, coverageName, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page1 = patientDao.findAllPaginated(null, null, null, "OSDE", null, 1, 2);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(2, page1.getItems().size());
        assertEquals(5, page1.getTotalItems());
        assertEquals(3, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
        assertTrue(page1.getItems().stream().allMatch(p -> "OSDE".equals(p.getCoverageName())));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage2(){
        // 1. Precondiciones
        for (int i = 1; i <= 7; i++) {
            UUID userId = insertTestUser("DNI000000" + i, "patient" + i + "@example.com", "+54-11-0000-000" + i);
            String coverageName = (i <= 5) ? "OSDE" : "Swiss Medical"; // 5 OSDE, 2 Swiss Medical
            insertTestPatient(userId, "AFF00000" + i, coverageName, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page2 = patientDao.findAllPaginated(null, null, null, "OSDE", null, 2, 2);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(2, page2.getItems().size());
        assertEquals(5, page2.getTotalItems());
        assertEquals(3, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
        assertTrue(page2.getItems().stream().allMatch(p -> "OSDE".equals(p.getCoverageName())));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage3LastPage(){
        // 1. Precondiciones
        for (int i = 1; i <= 7; i++) {
            UUID userId = insertTestUser("DNI000000" + i, "patient" + i + "@example.com", "+54-11-0000-000" + i);
            String coverageName = (i <= 5) ? "OSDE" : "Swiss Medical"; // 5 OSDE, 2 Swiss Medical
            insertTestPatient(userId, "AFF00000" + i, coverageName, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page3 = patientDao.findAllPaginated(null, null, null, "OSDE", null, 3, 2);

        // 3. Postcondiciones
        assertNotNull(page3);
        assertEquals(1, page3.getItems().size());
        assertEquals(5, page3.getTotalItems());
        assertEquals(3, page3.getTotalPages());
        assertEquals(3, page3.getCurrentPage());
        assertTrue(page3.getItems().stream().allMatch(p -> "OSDE".equals(p.getCoverageName())));
    }

}
