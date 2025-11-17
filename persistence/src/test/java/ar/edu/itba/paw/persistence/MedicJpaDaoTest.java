package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.model.Medic;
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
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.sql.Time;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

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
    public void testCreate(){
        // 1. Precondiciones
        User user = getUser();

        // 2. Ejercitar la class under test
        Medic medic = medicDao.create(user.getId(), "MED999999", SPECIALTY);
        em.flush();

        //3. Postcondiciones
        assertNotNull(medic);
        assertEquals(4, JdbcTestUtils.countRowsInTable(jdbcTemplate, "medics"));
        int createdCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "medics", "id = '" + medic.getId().toString() + "'");
        assertEquals(1, createdCount);
        assertEquals(user.getId(), medic.getUser().getId());
        assertEquals("MED999999", medic.getLicenseNumber());
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        String medicId = jdbcTemplate.queryForObject(
                "SELECT id FROM medics WHERE license_number = ?",
                String.class,
                LICENSE_NUMBER
        );
        jdbcTemplate.update("DELETE FROM appointments WHERE medic_id = ?", medicId);
        jdbcTemplate.update("DELETE FROM exams WHERE medic_id = ?", medicId);
        jdbcTemplate.update("DELETE FROM request_prescriptions WHERE medic_id = ?", medicId);
        jdbcTemplate.update("DELETE FROM prescriptions WHERE medic_id = ?", medicId);


        // 2. Ejercitar la class under test
        medicDao.delete(UUID.fromString(medicId));
        em.flush();

        // 3. Postcondiciones
        assertEquals(2, JdbcTestUtils.countRowsInTable(jdbcTemplate, "medics"));
        int deletedCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "medics", "id = '" + medicId + "'");
        assertEquals(0, deletedCount);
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
        Medic medic = medicDao.findAll(null, SPECIALTY, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(medic);
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testFindByInvalidSpecialty(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findAll(null, SPECIALTY+INVALID_SUFFIX, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNull(medic);
    }

    @Rollback
    @Test
    public void testFindByLicenseNumber(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findAll(null, null, LICENSE_NUMBER).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNotNull(medic);
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
    }

    @Rollback
    @Test
    public void testFindByInvalidLicenseNumber(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findAll(null, null, LICENSE_NUMBER+INVALID_SUFFIX).stream().findFirst().orElse(null);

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
        final java.util.Map<String, Object> row = jdbcTemplate.queryForMap(
                "SELECT name, address, city, postal_code, country, appointment_duration FROM medics WHERE id = ?",
                medicId
        );
        assertNotNull(row);
        assertEquals(NEW_OFFICE_NAME, row.get("name"));
        assertEquals(NEW_OFFICE_ADDRESS, row.get("address"));
        assertEquals(NEW_OFFICE_CITY, row.get("city"));
        assertEquals(NEW_OFFICE_POSTAL_CODE, row.get("postal_code"));
        assertEquals(NEW_OFFICE_COUNTRY, row.get("country"));
        Time t = (Time) row.get("appointment_duration");
        assertNotNull(t);
        assertEquals(newAppointmentDuration, t.toLocalTime());
        int officeUpdatedCount = JdbcTestUtils.countRowsInTableWhere(
            jdbcTemplate,
            "medics",
            "id = '" + medicId + "' AND name = '" + NEW_OFFICE_NAME.replace("'", "''") + "' AND address = '" + NEW_OFFICE_ADDRESS.replace("'", "''") + "' AND city = '" + NEW_OFFICE_CITY.replace("'", "''") + "' AND postal_code = '" + NEW_OFFICE_POSTAL_CODE.replace("'", "''") + "' AND country = '" + NEW_OFFICE_COUNTRY.replace("'", "''") + "'"
        );
        assertEquals(1, officeUpdatedCount);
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

        Medic medic = em.find(Medic.class, UUID.fromString(medicId));

        // 2. Ejercitar la class under test
        Medic updatedMedic = medicDao.update(UUID.fromString(medicId), medic.getLicenseNumber(), NEW_SPECIALTY, 
                NEW_OFFICE_ADDRESS, NEW_OFFICE_CITY, NEW_OFFICE_POSTAL_CODE, NEW_OFFICE_COUNTRY);
        em.flush();

        // 3. Postcondiciones
        assertNotNull(updatedMedic);
        assertEquals(NEW_SPECIALTY, updatedMedic.getSpecialty());
        int updatedCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "medics", "id = '" + medicId + "' AND specialty = '" + NEW_SPECIALTY.replace("'", "''") + "'");
        assertEquals(1, updatedCount);
    }



    @Rollback
    @Test
    public void testFindMedicsWithMultipleFilters(){
        // 1. Precondiciones
        UUID userId1 = getUserId1();
        UUID medicId1 = getMedicId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> result = medicDao.findAllPaginated(userId1, SPECIALTY, "MED123456", 1, 10);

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
        PaginatedResult<Medic> page1 = medicDao.findAllPaginated(null, null, null, 1, 2);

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
        PaginatedResult<Medic> page2 = medicDao.findAllPaginated(null, null, null, 2, 2);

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
        PaginatedResult<Medic> page1 = medicDao.findAllPaginated(null, SPECIALTY, null, 1, 1);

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
        PaginatedResult<Medic> page2 = medicDao.findAllPaginated(null, SPECIALTY, null, 2, 1);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(1, page2.getItems().size());
        assertEquals(2, page2.getTotalItems());
        assertEquals(2, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
        assertTrue(page2.getItems().stream().allMatch(m -> SPECIALTY.equals(m.getSpecialty())));
    }

}
