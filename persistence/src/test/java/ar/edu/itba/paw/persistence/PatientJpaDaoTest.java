package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientStats;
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
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.util.Optional;
import java.util.List;
import java.util.UUID;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static ar.edu.itba.paw.persistence.TestUtils.countStatements;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class PatientJpaDaoTest {

    private static final String  ID_NUMBER = "DNI2345678";
    private static final String  EMAIL     = "marie@example.com";

    private static final String AFFILIATE_NUMBER = "AFF123456";
    private static final String COVERAGE_NAME = "HealthPlus";
    private static final String COVERAGE_PLAN = "Premium";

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

    private UUID getPatientId1() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT p.id FROM patients p JOIN users u ON p.user_id = u.id WHERE u.email = ?",
                        String.class,
                        "marie@example.com"
                )
        );
    }

    private UUID getUserId1() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT id FROM users WHERE email = ?",
                        String.class,
                        "marie@example.com"
                )
        );
    }

    private User getUser() {
        return jdbcTemplate.queryForObject(
                "SELECT id, id_number, first_name, last_name, date_of_birth, email, mobile, password_hash, locale FROM users WHERE email = ?",
                (rs, rowNum) -> {
                    String id = rs.getString("id");
                    String idNumber = rs.getString("id_number");
                    String firstName = rs.getString("first_name");
                    String lastName = rs.getString("last_name");
                    java.sql.Date dob = rs.getDate("date_of_birth");
                    java.time.LocalDate dateOfBirth = dob != null ? dob.toLocalDate() : null;
                    String email = rs.getString("email");
                    String mobile = rs.getString("mobile");
                    String passwordHash = rs.getString("password_hash");
                    String locale = rs.getString("locale");

                    User u = new User(idNumber, firstName, lastName, dateOfBirth, email, mobile, passwordHash, locale);
                    u.setId(java.util.UUID.fromString(id));
                    return u;
                },
                "ada@example.com"
        );
    }


    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones
        User user = getUser();

        // 2. Ejercitar la class under test
        Patient patient = patientDao.create(user.getId(), COVERAGE_NAME, COVERAGE_PLAN, "AFF999999");
        em.flush();

        //3. Postcondiciones
        assertNotNull(patient);
        TestUtils.assertRowCount(jdbcTemplate, 4, "patients");
        TestUtils.assertRowCount(jdbcTemplate, 1, "patients", "id = ?", patient.getId());
        assertEquals(user.getId(), patient.getUser().getId());
        assertEquals("AFF999999", patient.getAffiliateNumber());
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
        assertEquals(COVERAGE_PLAN, patient.getCoveragePlan());

        TestUtils.assertRowCount(jdbcTemplate, 1, "patients",
                "id = ? AND user_id = ? AND affiliate_number = ? AND coverage_name = ? AND coverage_plan = ?",
                patient.getId(), patient.getUser().getId(), "AFF999999", COVERAGE_NAME, COVERAGE_PLAN);
    }

    @Rollback
    @Test
    public void testFindByAffiliateNumber(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findByAffiliateNumber(AFFILIATE_NUMBER).orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidAffiliateNumber(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findByAffiliateNumber(AFFILIATE_NUMBER + INVALID_SUFFIX).orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByIdNumber(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, null, ID_NUMBER, null, 1, 10).getItems().stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(ID_NUMBER, patient.getUser().getIdNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidIdNumber(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, null, ID_NUMBER + INVALID_SUFFIX, null, 1, 10).getItems().stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByCoverageName(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, null, null, COVERAGE_NAME, 1, 10).getItems().stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(patient);
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
    }

    @Rollback
    @Test
    public void testFindByInvalidCoverageName(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Patient patient = patientDao.findAll(null, null, null, null, COVERAGE_NAME + INVALID_SUFFIX, 1, 10).getItems().stream().findFirst().orElse(null);

        //3. Postcondiciones
        Assert.assertNull(patient);
    }

    @Rollback
    @Test
    public void testFindByUserId(){
        // 1. Precondiciones
        String userId = getUserIdByEmail(EMAIL);

        // 2. Ejercitar la class under test
        Optional<Patient> patientOpt = patientDao.findByUserId(java.util.UUID.fromString(userId));

        // 3. Postcondiciones
        assertTrue(patientOpt.isPresent());
        Patient patient = patientOpt.get();
        assertEquals(java.util.UUID.fromString(userId), patient.getUser().getId());
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidUserId(){
        // 1. Precondiciones
        java.util.UUID invalidUserId = java.util.UUID.randomUUID();

        // 2. Ejercitar la class under test
        Optional<Patient> patient = patientDao.findByUserId(invalidUserId);

        // 3. Postcondiciones
        assertFalse(patient.isPresent());
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        Optional<Patient> patientOpt = patientDao.findById(patientId);

        // 3. Postcondiciones
        assertTrue(patientOpt.isPresent());
        Patient patient = patientOpt.get();
        assertEquals(patientId, patient.getId());
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
    }

    @Rollback
    @Test
    public void detailLoadsUserWithoutAnOpenSession() {
        Patient patient = patientDao.findDetailById(getPatientId1()).orElseThrow();
        TestTransaction.end();

        assertEquals(List.of("Marie", "Curie"), List.of(patient.getFirstName(), patient.getLastName()));
        assertEquals(EMAIL, patient.getEmail());
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
    }

    @Rollback
    @Test
    public void testFindByInvalidId(){
        // 1. Precondiciones
        java.util.UUID invalidId = java.util.UUID.randomUUID();

        // 2. Ejercitar la class under test
        Optional<Patient> patient = patientDao.findById(invalidId);

        // 3. Postcondiciones
        assertFalse(patient.isPresent());
    }

    @Rollback
    @Test
    public void testFindByEmail(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Optional<Patient> patientOpt = patientDao.findByEmail(EMAIL);

        // 3. Postcondiciones
        assertTrue(patientOpt.isPresent());
        Patient patient = patientOpt.get();
        assertEquals(EMAIL, patient.getUser().getEmail());
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
        assertEquals(COVERAGE_NAME, patient.getCoverageName());
    }

    @Rollback
    @Test
    public void testFindByInvalidEmail(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Optional<Patient> patient = patientDao.findByEmail(INVALID_EMAIL);

        // 3. Postcondiciones
        assertFalse(patient.isPresent());
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        Patient updatedPatient = patientDao.update(patientId,
                NEW_COVERAGE_NAME, NEW_COVERAGE_PLAN, NEW_AFFILIATE_NUMBER);

        em.flush();
        // 3. Postcondiciones
        assertNotNull(updatedPatient);
        assertEquals(patientId, updatedPatient.getId());
        assertEquals(NEW_COVERAGE_NAME, updatedPatient.getCoverageName());
        assertEquals(NEW_COVERAGE_PLAN, updatedPatient.getCoveragePlan());
        assertEquals(NEW_AFFILIATE_NUMBER, updatedPatient.getAffiliateNumber());

        TestUtils.assertRowCount(jdbcTemplate, 1, "patients",
                "id = ? AND coverage_name = ? AND coverage_plan = ? AND affiliate_number = ?",
                patientId, NEW_COVERAGE_NAME, NEW_COVERAGE_PLAN, NEW_AFFILIATE_NUMBER);
    }

    @Rollback
    @Test
    public void testFindPatientsWithMultipleFilters(){
        // 1. Precondiciones
        UUID userId1 = getUserId1();
        UUID patientId1 = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> result = patientDao.findAll(userId1, null, "AFF123456", "DNI2345678", "HealthPlus", 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals(1, result.getTotalItems());
        assertEquals(patientId1, result.getItems().get(0).getId());
        assertEquals("AFF123456", result.getItems().get(0).getAffiliateNumber());
        assertEquals("HealthPlus", result.getItems().get(0).getCoverageName());
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page1 = patientDao.findAll(null, null, null, null, null, 1, 2);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(2, page1.getItems().size());
        assertEquals(3, page1.getTotalItems());
        assertEquals(2, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
    }

    @Rollback
    @Test
    public void testPaginationPage2(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page2 = patientDao.findAll(null, null, null, null, null, 2, 2);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(1, page2.getItems().size());
        assertEquals(3, page2.getTotalItems());
        assertEquals(2, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage1(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page1 = patientDao.findAll(null, null, null, null, "HealthPlus", 1, 1);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(1, page1.getItems().size());
        assertEquals(2, page1.getTotalItems());
        assertEquals(2, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
        assertTrue(page1.getItems().stream().allMatch(p -> "HealthPlus".equals(p.getCoverageName())));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage2(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> page2 = patientDao.findAll(null, null, null, null, "HealthPlus", 2, 1);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(1, page2.getItems().size());
        assertEquals(2, page2.getTotalItems());
        assertEquals(2, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
        assertTrue(page2.getItems().stream().allMatch(p -> "HealthPlus".equals(p.getCoverageName())));
    }


    @Rollback
    @Test
    public void testGetStats() {
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la clase bajo prueba
        Optional<PatientStats> result = patientDao.getStats(patientId);

        // 3. Postcondiciones
        assertTrue(result.isPresent());
        PatientStats stats = result.get();
        assertEquals(jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT medic_id) FROM appointments WHERE patient_id = ?", Long.class, patientId.toString()).longValue(),
                stats.getUniqueMedicsCount());
        assertEquals(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM appointments WHERE patient_id = ? AND appointment_at > CURRENT_TIMESTAMP", Long.class, patientId.toString()).longValue(),
                stats.getUpcomingAppointmentsCount());
        assertEquals(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM exams WHERE patient_id = ? AND result_response IS NULL", Long.class, patientId.toString()).longValue(),
                stats.getPendingExamsCount());
        assertEquals(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM prescriptions WHERE patient_id = ? AND is_bought = FALSE", Long.class, patientId.toString()).longValue(),
                stats.getActivePrescriptionsCount());
    }

    @Rollback
    @Test
    public void testGetStatsMissingPatient() {
        // 1. Precondiciones
        UUID missingId = UUID.randomUUID();

        // 2. Ejercitar la clase bajo prueba
        Optional<PatientStats> result = patientDao.getStats(missingId);

        // 3. Postcondiciones
        assertFalse(result.isPresent());
    }

    @Test
    public void testFindAllLoadsUserNamesInBoundedQueries() {
        long singleItemQueries = countStatements(em, () -> patientDao.findAll(null, null, null, null, null, 1, 1).getItems()
                .stream().map(p -> p.getFirstName() + " " + p.getLastName()).toList());
        long fullPageQueries = countStatements(em, () -> patientDao.findAll(null, null, null, null, null, 1, 10).getItems()
                .stream().map(p -> p.getFirstName() + " " + p.getLastName()).toList());

        assertTrue(patientDao.findAll(null, null, null, null, null, 1, 10).getItems().size() > 1);
        assertEquals(singleItemQueries, fullPageQueries);
    }

    @Test
    public void testFindAllFiltersByFullNameIgnoringCase() {
        PaginatedResult<Patient> result = patientDao.findAll(null, "mARIE cur", null, null, null, 1, 10);

        assertEquals(1, result.getItems().size());
        assertEquals("Marie", result.getItems().get(0).getFirstName());
    }

    @Test
    public void testFindAllFiltersByPartialLastName() {
        PaginatedResult<Patient> result = patientDao.findAll(null, "gome", null, null, null, 1, 10);

        assertEquals(1, result.getItems().size());
        assertEquals("Luis", result.getItems().get(0).getFirstName());
    }

    @Test
    public void testFindAllWithUnknownNameReturnsEmptyPage() {
        PaginatedResult<Patient> result = patientDao.findAll(null, "nobody", null, null, null, 1, 10);

        assertEquals(0, result.getTotalItems());
        assertTrue(result.getItems().isEmpty());
    }
}
