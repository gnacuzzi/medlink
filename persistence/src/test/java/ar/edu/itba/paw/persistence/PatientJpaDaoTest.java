package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PatientDao;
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

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.insertTestPatient;
import static ar.edu.itba.paw.persistence.TestUtils.insertTestUser;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class PatientJpaDaoTest {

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

    private static final String TEST_ID_NUMBER_1 = "DNI1111111";
    private static final String TEST_ID_NUMBER_2 = "DNI2222222";
    private static final String TEST_ID_NUMBER_3 = "DNI3333333";

    private static final String TEST_EMAIL_1 = "patient1@example.com";
    private static final String TEST_EMAIL_2 = "patient2@example.com";
    private static final String TEST_EMAIL_3 = "patient3@example.com";

    private static final String TEST_MOBILE_1 = "+54-11-1111-1111";
    private static final String TEST_MOBILE_2 = "+54-11-2222-2222";
    private static final String TEST_MOBILE_3 = "+54-11-3333-3333";

    private static final String TEST_AFFILIATE_1 = "AFF111111";
    private static final String TEST_AFFILIATE_2 = "AFF222222";
    private static final String TEST_AFFILIATE_3 = "AFF333333";

    private static final String TEST_COVERAGE_OSDE = "OSDE";
    private static final String TEST_COVERAGE_SWISS = "Swiss Medical";

    private static final String TEST_PLAN_210 = "Plan 210";
    private static final String TEST_PLAN_SMG = "Plan SMG";
    private static final String TEST_PLAN_410 = "Plan 410";

    private static final String NEW_COVERAGE_NAME = "NewHealth";
    private static final String NEW_COVERAGE_PLAN = "Standard";
    private static final String NEW_AFFILIATE_NUMBER = "NEW123456";

    private static final String INVALID_SUFFIX = "invalid!";
    private static final String INVALID_EMAIL = "invalid@email.com";

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PatientDao patientDao;

    @Autowired
    private DataSource ds;

    @PersistenceContext
    private EntityManager em;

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
        String patientId = TestUtils.insertTestUserAndPatient(jdbcTemplate);

        // 2. Ejercitar la class under test
        patientDao.delete(java.util.UUID.fromString(patientId));

        //3. Postcondiciones
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "patients"));
    }

    @Rollback
    @Test
    public void testFindByAffiliateNumber(){
        // 1. Precondiciones
        TestUtils.insertTestUserAndPatient(jdbcTemplate);

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, AFFILIATE_NUMBER, null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidAffiliateNumber(){
        // 1. Precondiciones
        TestUtils.insertTestUserAndPatient(jdbcTemplate);

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, AFFILIATE_NUMBER+INVALID_SUFFIX, null, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByIdNumber(){
        // 1. Precondiciones
        TestUtils.insertTestUserAndPatient(jdbcTemplate);

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, ID_NUMBER, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(ID_NUMBER, patient.getUser().getIdNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidIdNumber(){
        // 1. Precondiciones
        TestUtils.insertTestUserAndPatient(jdbcTemplate);

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, ID_NUMBER+INVALID_SUFFIX, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByCoverageName(){
        // 1. Precondiciones
        TestUtils.insertTestUserAndPatient(jdbcTemplate);

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, null, COVERAGE_NAME).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
    }

    @Rollback
    @Test
    public void testFindByInvalidCoverageName(){
        // 1. Precondiciones
        TestUtils.insertTestUserAndPatient(jdbcTemplate);

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, null, COVERAGE_NAME+INVALID_SUFFIX).stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByUserId(){
        // 1. Precondiciones
        TestUtils.insertTestUserAndPatient(jdbcTemplate);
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
        TestUtils.insertTestUserAndPatient(jdbcTemplate);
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
        String patientId = TestUtils.insertTestUserAndPatient(jdbcTemplate);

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
        TestUtils.insertTestUserAndPatient(jdbcTemplate);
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
        TestUtils.insertTestUserAndPatient(jdbcTemplate);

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
        TestUtils.insertTestUserAndPatient(jdbcTemplate);

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findByEmail(INVALID_EMAIL);

        // 3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones
        String patientId = TestUtils.insertTestUserAndPatient(jdbcTemplate);
        Patient patient = patientDao.findById(java.util.UUID.fromString(patientId));

        // 2. Ejercitar la class under test
        patient.setCoverageName(NEW_COVERAGE_NAME);
        patient.setCoveragePlan(NEW_COVERAGE_PLAN);
        patient.setAffiliateNumber(NEW_AFFILIATE_NUMBER);

        Patient updatedPatient = patientDao.update(patient);

        // 3. Postcondiciones
        assertNotNull(updatedPatient);
        assertEquals(patient.getId(), updatedPatient.getId());
        assertEquals(NEW_COVERAGE_NAME, updatedPatient.getCoverageName());
        assertEquals(NEW_COVERAGE_PLAN, updatedPatient.getCoveragePlan());
        assertEquals(NEW_AFFILIATE_NUMBER, updatedPatient.getAffiliateNumber());
    }

    @Rollback
    @Test
    public void testFindPatientsWithMultipleFilters(){
        // 1. Precondiciones
        UUID userId1 = insertTestUser(jdbcTemplate,TEST_ID_NUMBER_1, "patient", "dao", TEST_EMAIL_1, TEST_MOBILE_1);
        UUID userId2 = insertTestUser(jdbcTemplate,TEST_ID_NUMBER_2,"patient", "dao", TEST_EMAIL_2, TEST_MOBILE_2);
        UUID userId3 = insertTestUser(jdbcTemplate,TEST_ID_NUMBER_3, "patient", "dao",TEST_EMAIL_3, TEST_MOBILE_3);

        UUID patientId1 = insertTestPatient(jdbcTemplate,userId1, TEST_AFFILIATE_1, TEST_COVERAGE_OSDE, TEST_PLAN_210);
        UUID patientId2 = insertTestPatient(jdbcTemplate,userId2, TEST_AFFILIATE_2, TEST_COVERAGE_SWISS, TEST_PLAN_SMG);
        UUID patientId3 = insertTestPatient(jdbcTemplate,userId3, TEST_AFFILIATE_3, TEST_COVERAGE_OSDE, TEST_PLAN_410);

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> result = patientDao.findAllPaginated(userId1, TEST_AFFILIATE_1, TEST_ID_NUMBER_1, TEST_COVERAGE_OSDE, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals(1, result.getTotalItems());
        assertEquals(patientId1, result.getItems().get(0).getId());
        assertEquals(TEST_AFFILIATE_1, result.getItems().get(0).getAffiliateNumber());
        assertEquals(TEST_COVERAGE_OSDE, result.getItems().get(0).getCoverageName());
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones
        for (int i = 1; i <= 5; i++) {
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i, "patient", "dao", "patient" + i + "@example.com", "+54-11-0000-000" + i);
            insertTestPatient(jdbcTemplate, userId, "AFF00000" + i, "Coverage" + i, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page1 = patientDao.findAllPaginated(null, null, null, null, 1, 2);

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
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i, "patient", "dao", "patient" + i + "@example.com", "+54-11-0000-000" + i);
            insertTestPatient(jdbcTemplate, userId, "AFF00000" + i, "Coverage" + i, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page2 = patientDao.findAllPaginated(null, null, null, null, 2, 2);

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
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i, "patient", "dao", "patient" + i + "@example.com", "+54-11-0000-000" + i);
            insertTestPatient(jdbcTemplate, userId, "AFF00000" + i, "Coverage" + i, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page3 = patientDao.findAllPaginated(null, null, null, null, 3, 2);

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
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i, "patient", "dao", "patient" + i + "@example.com", "+54-11-0000-000" + i);
            String coverageName = (i <= 5) ? TEST_COVERAGE_OSDE : TEST_COVERAGE_SWISS;
            insertTestPatient(jdbcTemplate, userId, "AFF00000" + i, coverageName, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page1 = patientDao.findAllPaginated(null, null, null, TEST_COVERAGE_OSDE, 1, 2);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(2, page1.getItems().size());
        assertEquals(5, page1.getTotalItems());
        assertEquals(3, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
        assertTrue(page1.getItems().stream().allMatch(p -> TEST_COVERAGE_OSDE.equals(p.getCoverageName())));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage2(){
        // 1. Precondiciones
        for (int i = 1; i <= 7; i++) {
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i, "patient", "dao", "patient" + i + "@example.com", "+54-11-0000-000" + i);
            String coverageName = (i <= 5) ? TEST_COVERAGE_OSDE : TEST_COVERAGE_SWISS;
            insertTestPatient(jdbcTemplate,userId, "AFF00000" + i, coverageName, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page2 = patientDao.findAllPaginated(null, null, null, TEST_COVERAGE_OSDE, 2, 2);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(2, page2.getItems().size());
        assertEquals(5, page2.getTotalItems());
        assertEquals(3, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
        assertTrue(page2.getItems().stream().allMatch(p -> TEST_COVERAGE_OSDE.equals(p.getCoverageName())));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage3LastPage(){
        // 1. Precondiciones
        for (int i = 1; i <= 7; i++) {
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i, "patient", "dao", "patient" + i + "@example.com", "+54-11-0000-000" + i);
            String coverageName = (i <= 5) ? TEST_COVERAGE_OSDE : TEST_COVERAGE_SWISS;
            insertTestPatient(jdbcTemplate, userId, "AFF00000" + i, coverageName, "Plan" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page3 = patientDao.findAllPaginated(null, null, null, TEST_COVERAGE_OSDE, 3, 2);

        // 3. Postcondiciones
        assertNotNull(page3);
        assertEquals(1, page3.getItems().size());
        assertEquals(5, page3.getTotalItems());
        assertEquals(3, page3.getTotalPages());
        assertEquals(3, page3.getCurrentPage());
        assertTrue(page3.getItems().stream().allMatch(p -> TEST_COVERAGE_OSDE.equals(p.getCoverageName())));
    }

}
