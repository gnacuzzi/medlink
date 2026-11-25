package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.MedicStats;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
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
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.sql.Time;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static ar.edu.itba.paw.persistence.TestUtils.countStatements;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class MedicJpaDaoTest {

    private static final String  EMAIL     = "albert@example.com";
    private static final String LICENSE_NUMBER = "MED123456";
    private static final String SPECIALTY = "Cardiology";

    private static final String NEW_SPECIALTY = "Neurology";
    private static final String NEW_OFFICE_NAME = "New Office Name";
    private static final String NEW_OFFICE_ADDRESS = "New Office Address 123";
    private static final String NEW_OFFICE_CITY = "Buenos Aires";
    private static final String NEW_OFFICE_POSTAL_CODE = "C1000";
    private static final String NEW_OFFICE_COUNTRY = "Argentina";

    private static final String INVALID_SUFFIX = "invalid!";
    private static final String INVALID_EMAIL = "invalid@email.com";



    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MedicDao medicDao;

    @Autowired
    private DataSource ds;

    @PersistenceContext
    private EntityManager em;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    private String getMedicIdByLicenseNumber(String licenseNumber) {
        return jdbcTemplate.queryForObject(
                "SELECT id FROM medics WHERE license_number = ?",
                String.class,
                licenseNumber
        );
    }

    private String getUserIdByEmail(String email) {
        return jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?",
                String.class,
                email
        );
    }

    private UUID getMedicId1() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT m.id FROM medics m JOIN users u ON m.user_id = u.id WHERE u.email = ?",
                        String.class,
                        "albert@example.com"
                )
        );
    }

    private UUID getUserId1() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT id FROM users WHERE email = ?",
                        String.class,
                        "albert@example.com"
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
    public void testFindById(){
        // 1. Precondiciones
        String medicId = getMedicIdByLicenseNumber(LICENSE_NUMBER);

        // 2. Ejercitar la class under test
        Optional<Medic> medicOpt = medicDao.findById(UUID.fromString(medicId));

        // 3. Postcondiciones
        assertTrue(medicOpt.isPresent());
        Medic medic = medicOpt.get();
        assertEquals(UUID.fromString(medicId), medic.getId());
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void medicDetailDataRemainsReadableAfterTransactionEnds() {
        UUID medicId = getMedicId1();
        jdbcTemplate.update("INSERT INTO medic_accepted_coverages (medic_id, coverage_name) VALUES (?, ?), (?, ?)",
                medicId.toString(), "OSDE", medicId.toString(), "Swiss Medical");

        Medic medic = medicDao.findDetailById(medicId).orElseThrow();
        TestTransaction.end();

        assertEquals(List.of("Albert", "Einstein"), List.of(medic.getFirstName(), medic.getLastName()));
        assertEquals(EMAIL, medic.getEmail());
        assertEquals("+54-11-5555-0003", medic.getMobile());
        assertEquals(Set.of("OSDE", "Swiss Medical"), medic.getAcceptedCoverageNames());
    }

    @Rollback
    @Test
    public void medicDetailIncludesMedicsWithoutCoverages() {
        UUID medicId = getMedicId1();

        Medic medic = medicDao.findDetailById(medicId).orElseThrow();
        TestTransaction.end();

        assertEquals(EMAIL, medic.getEmail());
        assertTrue(medic.getAcceptedCoverageNames().isEmpty());
    }

    @Rollback
    @Test
    public void testFindByInvalidId(){
        // 1. Precondiciones
        UUID invalidId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        Optional<Medic> medic = medicDao.findById(invalidId);

        // 3. Postcondiciones
        assertFalse(medic.isPresent());
    }

    @Rollback
    @Test
    public void testFindByUserId(){
        // 1. Precondiciones
        String userId = getUserIdByEmail(EMAIL);

        // 2. Ejercitar la class under test
        Optional<Medic> medicOpt = medicDao.findByUserId(UUID.fromString(userId));

        // 3. Postcondiciones
        assertTrue(medicOpt.isPresent());
        Medic medic = medicOpt.get();
        assertEquals(UUID.fromString(userId), medic.getUser().getId());
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testFindByInvalidUserId(){
        // 1. Precondiciones
        UUID invalidUserId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        Optional<Medic> medic = medicDao.findByUserId(invalidUserId);

        // 3. Postcondiciones
        assertFalse(medic.isPresent());
    }

    @Rollback
    @Test
    public void testFindByEmail(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Optional<Medic> medicOpt = medicDao.findByEmail(EMAIL);

        // 3. Postcondiciones
        assertTrue(medicOpt.isPresent());
        Medic medic = medicOpt.get();
        assertEquals(EMAIL, medic.getUser().getEmail());
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testFindByInvalidEmail(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Optional<Medic> medic = medicDao.findByEmail(INVALID_EMAIL);

        // 3. Postcondiciones
        assertFalse(medic.isPresent());
    }

    @Rollback
    @Test
    public void testFindBySpecialty(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findAll(null, SPECIALTY, null, 1, 10).getItems().stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(medic);
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testFindByInvalidSpecialty(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findAll(null, SPECIALTY + INVALID_SUFFIX, null, 1, 10).getItems().stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNull(medic);
    }

    @Rollback
    @Test
    public void testFindByLicenseNumber(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findByLicenseNumber(LICENSE_NUMBER).orElse(null);

        //3. Postcondiciones
        assertNotNull(medic);
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidLicenseNumber(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findByLicenseNumber(LICENSE_NUMBER + INVALID_SUFFIX).orElse(null);

        //3. Postcondiciones
        assertNull(medic);
    }

    @Rollback
    @Test
    public void testUpdateOfficeData(){
        // 1. Precondiciones
        String medicId = String.valueOf(getMedicId1());

        LocalTime newAppointmentDuration = LocalTime.of(1, 0);

        // 2. Ejercitar la class under test
        medicDao.updateOfficeData(UUID.fromString(medicId), NEW_OFFICE_NAME, NEW_OFFICE_ADDRESS, NEW_OFFICE_CITY, NEW_OFFICE_POSTAL_CODE, NEW_OFFICE_COUNTRY, newAppointmentDuration);
        em.flush();

        // 3. Postcondiciones
        TestUtils.assertRowCount(jdbcTemplate, 1, "medics",
                "id = ? AND name = ? AND address = ? AND city = ? AND postal_code = ? AND country = ? AND appointment_duration = ?",
                medicId, NEW_OFFICE_NAME, NEW_OFFICE_ADDRESS, NEW_OFFICE_CITY,
                NEW_OFFICE_POSTAL_CODE, NEW_OFFICE_COUNTRY, Time.valueOf(newAppointmentDuration));
    }


    @Rollback
    @Test
    public void consultationDetailsAreStoredAndCanBeClearedIndependently() {
        UUID medicId = getMedicId1();
        BigDecimal price = new BigDecimal("18500.50");
        jdbcTemplate.update("INSERT INTO medic_accepted_coverages (medic_id, coverage_name) VALUES (?, ?)",
                medicId.toString(), "Old coverage");

        medicDao.updateConsultationDetails(medicId, price, Set.of("OSDE", "Swiss Medical"));
        em.flush();
        TestUtils.assertRowCount(jdbcTemplate, 1, "medics", "id = ? AND appointment_price = ?", medicId, price);
        assertEquals(Set.of("OSDE", "Swiss Medical"), Set.copyOf(jdbcTemplate.queryForList(
                "SELECT coverage_name FROM medic_accepted_coverages WHERE medic_id = ?",
                String.class, medicId.toString())));

        medicDao.updateConsultationDetails(medicId, null, Set.of());
        em.flush();
        TestUtils.assertRowCount(jdbcTemplate, 0, "medic_accepted_coverages", "medic_id = ?", medicId);
        TestUtils.assertRowCount(jdbcTemplate, 1, "medics", "id = ? AND appointment_price = ?", medicId, price);
    }

    @Rollback
    @Test
    public void testGetMedicSchedules(){
        // 1. Precondiciones
        String medicId = getMedicIdByLicenseNumber(LICENSE_NUMBER);

        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO schedules (" +
                            " id, medic_id, weekday, start_time, end_time, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, medicId);
            ps.setString(3, "MONDAY");
            ps.setTime(4, java.sql.Time.valueOf("09:00:00"));
            ps.setTime(5, java.sql.Time.valueOf("17:00:00"));
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });

        // 2. Ejercitar la class under test
        var schedules = medicDao.getMedicSchedules(UUID.fromString(medicId));

        // 3. Postcondiciones
        assertNotNull(schedules);
        assertEquals(1, schedules.size());
    }

    @Rollback
    @Test
    public void testGetMedicSchedulesNoSchedules(){
        // 1. Precondiciones
        String medicId = getMedicIdByLicenseNumber(LICENSE_NUMBER);

        // 2. Ejercitar la class under test
        var schedules = medicDao.getMedicSchedules(UUID.fromString(medicId));

        // 3. Postcondiciones
        assertNotNull(schedules);
        assertEquals(0, schedules.size());
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones
        String medicId = getMedicIdByLicenseNumber(LICENSE_NUMBER);

        // 2. Ejercitar la class under test
        Medic updatedMedic = medicDao.update(UUID.fromString(medicId), LICENSE_NUMBER, NEW_SPECIALTY,
                NEW_OFFICE_ADDRESS, NEW_OFFICE_CITY, NEW_OFFICE_POSTAL_CODE, NEW_OFFICE_COUNTRY);
        em.flush();

        // 3. Postcondiciones
        assertNotNull(updatedMedic);
        assertEquals(NEW_SPECIALTY, updatedMedic.getSpecialty());
        TestUtils.assertRowCount(jdbcTemplate, 1, "medics",
                "id = ? AND license_number = ? AND specialty = ? AND address = ? AND city = ? AND postal_code = ? AND country = ?",
                medicId, LICENSE_NUMBER, NEW_SPECIALTY, NEW_OFFICE_ADDRESS, NEW_OFFICE_CITY,
                NEW_OFFICE_POSTAL_CODE, NEW_OFFICE_COUNTRY);
    }



    @Rollback
    @Test
    public void testFindMedicsWithMultipleFilters(){
        // 1. Precondiciones
        UUID userId1 = getUserId1();
        UUID medicId1 = getMedicId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> result = medicDao.findAll(userId1, SPECIALTY, "MED123456", 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals(1, result.getTotalItems());
        assertEquals(medicId1, result.getItems().get(0).getId());
        assertEquals(SPECIALTY, result.getItems().get(0).getSpecialty());
        assertEquals("MED123456", result.getItems().get(0).getLicenseNumber());
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> page1 = medicDao.findAll(null, null, null, 1, 2);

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
        PaginatedResult<Medic> page2 = medicDao.findAll(null, null, null, 2, 2);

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
        PaginatedResult<Medic> page1 = medicDao.findAll(null, SPECIALTY, null, 1, 1);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(1, page1.getItems().size());
        assertEquals(2, page1.getTotalItems());
        assertEquals(2, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
        assertTrue(page1.getItems().stream().allMatch(m -> SPECIALTY.equals(m.getSpecialty())));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage2(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> page2 = medicDao.findAll(null, SPECIALTY, null, 2, 1);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(1, page2.getItems().size());
        assertEquals(2, page2.getTotalItems());
        assertEquals(2, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
        assertTrue(page2.getItems().stream().allMatch(m -> SPECIALTY.equals(m.getSpecialty())));
    }

    @Rollback
    @Test
    public void testGetStats() {
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        // 2. Ejercitar la clase bajo prueba
        Optional<MedicStats> result = medicDao.getStats(medicId);

        // 3. Postcondiciones
        assertTrue(result.isPresent());
        MedicStats stats = result.get();
        assertEquals(jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT patient_id) FROM appointments WHERE medic_id = ?", Long.class, medicId.toString()).longValue(),
                stats.getUniquePatientsCount());
        assertEquals(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM appointments WHERE medic_id = ? AND appointment_at > CURRENT_TIMESTAMP", Long.class, medicId.toString()).longValue(),
                stats.getUpcomingAppointmentsCount());
        assertEquals(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM exams WHERE medic_id = ? AND result_response IS NULL", Long.class, medicId.toString()).longValue(),
                stats.getPendingExamsCount());
        assertEquals(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM request_prescriptions WHERE medic_id = ? AND status = 'PENDING'", Long.class, medicId.toString()).longValue(),
                stats.getPendingPrescriptionRequestsCount());
    }

    @Rollback
    @Test
    public void testGetStatsMissingMedic() {
        // 1. Precondiciones
        UUID missingId = UUID.randomUUID();

        // 2. Ejercitar la clase bajo prueba
        Optional<MedicStats> result = medicDao.getStats(missingId);

        // 3. Postcondiciones
        assertFalse(result.isPresent());
    }

    @Test
    public void testFindAllLoadsUserNamesInBoundedQueries() {
        long singleItemQueries = countStatements(em, () -> medicDao.findAll(null, null, null, 1, 1).getItems()
                .stream().map(m -> m.getFirstName() + " " + m.getLastName()).toList());
        long fullPageQueries = countStatements(em, () -> medicDao.findAll(null, null, null, 1, 10).getItems()
                .stream().map(m -> m.getFirstName() + " " + m.getLastName()).toList());

        assertTrue(medicDao.findAll(null, null, null, 1, 10).getItems().size() > 1);
        assertEquals(singleItemQueries, fullPageQueries);
    }
}
