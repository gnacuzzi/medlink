package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.UserDao;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.*;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class MedicJpaDaoTest {

    private static final String  ID_NUMBER = "DNI1234567";
    private static final String  FIRST     = "Ada";
    private static final String  LAST      = "Lovelace";
    private static final LocalDate DOB     = LocalDate.of(1990, 1, 1);
    private static final String  EMAIL     = "ada@example.com";
    private static final String  MOBILE    = "+54-11-5555-0000";
    private static final String  PWD_HASH  = "$2a$10$hashDeEjemplo";
    private static final String LICENSE_NUMBER = "MED123456";
    private static final String SPECIALTY = "Cardiology";

    private static final String TEST_ID_NUMBER_1 = "DNI1111111";
    private static final String TEST_ID_NUMBER_2 = "DNI2222222";
    private static final String TEST_ID_NUMBER_3 = "DNI3333333";
    private static final String TEST_EMAIL_1 = "medic1@example.com";
    private static final String TEST_EMAIL_2 = "medic2@example.com";
    private static final String TEST_EMAIL_3 = "medic3@example.com";
    private static final String TEST_MOBILE_1 = "+54-11-1111-1111";
    private static final String TEST_MOBILE_2 = "+54-11-2222-2222";
    private static final String TEST_MOBILE_3 = "+54-11-3333-3333";
    private static final String TEST_LICENSE_1 = "LIC111111";
    private static final String TEST_LICENSE_2 = "LIC222222";
    private static final String TEST_LICENSE_3 = "LIC333333";
    private static final String TEST_SPECIALTY_NEUROLOGY = "Neurology";

    private static final String NEW_SPECIALTY = "Neurology";
    private static final String NEW_OFFICE_NAME = "New Office Name";
    private static final String NEW_OFFICE_ADDRESS = "New Office Address 123";
    private static final String NEW_OFFICE_CITY = "Buenos Aires";
    private static final String NEW_OFFICE_POSTAL_CODE = "C1000";
    private static final String NEW_OFFICE_COUNTRY = "Argentina";

    private static final String INVALID_SUFFIX = "invalid!";
    private static final String INVALID_EMAIL = "invalid@email.com";

    private static final String GENERIC_USER = "user";


    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MedicDao medicDao;

    @Autowired
    private UserDao userDao;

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


    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        final java.sql.Date dobSql = java.sql.Date.valueOf(DOB);

        String userId = UUID.randomUUID().toString();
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
        user.setId(UUID.fromString(userId));
        user.setIdNumber(ID_NUMBER);
        user.setFirstName(FIRST);
        user.setLastName(LAST);
        user.setDateOfBirth(DOB);
        user.setEmail(EMAIL);
        user.setMobile(MOBILE);
        user.setPasswordHash(PWD_HASH);

        // 2. Ejercitar la class under test
        Medic medic = medicDao.create(new Medic(user, LICENSE_NUMBER, SPECIALTY));

        //3. Postcondiciones
        assertNotNull(medic);
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "medics"));
        assertEquals(user.getId(), medic.getUser().getId());
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);
        String medicId = jdbcTemplate.queryForObject(
                "SELECT id FROM medics WHERE license_number = ?",
                String.class,
                LICENSE_NUMBER
        );

        // 2. Ejercitar la class under test
        medicDao.delete(UUID.fromString(medicId));

        // 3. Postcondiciones
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "medics"));
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);
        String medicId = getMedicIdByLicenseNumber(LICENSE_NUMBER);

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findById(UUID.fromString(medicId));

        // 3. Postcondiciones
        assertNotNull(medic);
        assertEquals(UUID.fromString(medicId), medic.getId());
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testFindByInvalidId(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);
        UUID invalidId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findById(invalidId);

        // 3. Postcondiciones
        assertNull(medic);
    }

    @Rollback
    @Test
    public void testFindByUserId(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);
        String userId = getUserIdByEmail(EMAIL);

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findByUserId(UUID.fromString(userId));

        // 3. Postcondiciones
        assertNotNull(medic);
        assertEquals(UUID.fromString(userId), medic.getUser().getId());
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testFindByInvalidUserId(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);
        UUID invalidUserId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findByUserId(invalidUserId);

        // 3. Postcondiciones
        assertNull(medic);
    }

    @Rollback
    @Test
    public void testFindByEmail(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findByEmail(EMAIL);

        // 3. Postcondiciones
        assertNotNull(medic);
        assertEquals(EMAIL, medic.getUser().getEmail());
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
        assertEquals(SPECIALTY, medic.getSpecialty());
    }

    @Rollback
    @Test
    public void testFindByInvalidEmail(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findByEmail(INVALID_EMAIL);

        // 3. Postcondiciones
        assertNull(medic);
    }

    @Rollback
    @Test
    public void testFindBySpecialty(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);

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
        insertTestUserAndMedic(jdbcTemplate);

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findAll(null, SPECIALTY+INVALID_SUFFIX, null).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNull(medic);
    }

    @Rollback
    @Test
    public void testFindByLicenseNumber(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);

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
        insertTestUserAndMedic(jdbcTemplate);

        // 2. Ejercitar la class under test
        Medic medic = medicDao.findAll(null, null, LICENSE_NUMBER+INVALID_SUFFIX).stream().findFirst().orElse(null);

        //3. Postcondiciones
        assertNull(medic);
    }

    @Rollback
    @Test
    public void testUpdateOfficeData(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);

        String medicId = jdbcTemplate.queryForObject(
                "SELECT id FROM medics WHERE license_number = ?",
                String.class,
                LICENSE_NUMBER
        );

        LocalTime newAppointmentDuration = LocalTime.of(1, 0);

        // 2. Ejercitar la class under test
        medicDao.updateOfficeData(UUID.fromString(medicId), NEW_OFFICE_NAME, NEW_OFFICE_ADDRESS, NEW_OFFICE_CITY, NEW_OFFICE_POSTAL_CODE, NEW_OFFICE_COUNTRY, newAppointmentDuration);

        // 3. Postcondiciones
        Medic updatedMedic = medicDao.findById(UUID.fromString(medicId));
        assertNotNull(updatedMedic);
        assertEquals(NEW_OFFICE_ADDRESS, updatedMedic.getAddress());
    }


    @Rollback
    @Test
    public void testGetMedicSchedules(){
        // 1. Precondiciones
        insertTestUserAndMedic(jdbcTemplate);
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
        insertTestUserAndMedic(jdbcTemplate);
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
        insertTestUserAndMedic(jdbcTemplate);
        String medicId = getMedicIdByLicenseNumber(LICENSE_NUMBER);

        Medic medic = medicDao.findById(UUID.fromString(medicId));
        medic.setSpecialty(NEW_SPECIALTY);

        // 2. Ejercitar la class under test
        Medic updatedMedic = medicDao.update(medic);

        // 3. Postcondiciones
        assertNotNull(updatedMedic);
        assertEquals(NEW_SPECIALTY, updatedMedic.getSpecialty());
    }



    @Rollback
    @Test
    public void testFindMedicsWithMultipleFilters(){
        // 1. Precondiciones
        UUID userId1 = insertTestUser(jdbcTemplate, TEST_ID_NUMBER_1, GENERIC_USER, GENERIC_USER, TEST_EMAIL_1, TEST_MOBILE_1);
        UUID userId2 = insertTestUser(jdbcTemplate, TEST_ID_NUMBER_2, GENERIC_USER, GENERIC_USER,TEST_EMAIL_2, TEST_MOBILE_2);
        UUID userId3 = insertTestUser(jdbcTemplate, TEST_ID_NUMBER_3, GENERIC_USER, GENERIC_USER,TEST_EMAIL_3, TEST_MOBILE_3);

        UUID medicId1 = insertTestMedic(jdbcTemplate, userId1, TEST_LICENSE_1, SPECIALTY);
        UUID medicId2 = insertTestMedic(jdbcTemplate, userId2, TEST_LICENSE_2, TEST_SPECIALTY_NEUROLOGY);
        UUID medicId3 = insertTestMedic(jdbcTemplate, userId3, TEST_LICENSE_3, SPECIALTY);

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> result = medicDao.findAllPaginated(userId1, SPECIALTY, TEST_LICENSE_1, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals(1, result.getTotalItems());
        assertEquals(medicId1, result.getItems().get(0).getId());
        assertEquals(SPECIALTY, result.getItems().get(0).getSpecialty());
        assertEquals(TEST_LICENSE_1, result.getItems().get(0).getLicenseNumber());
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones
        for (int i = 1; i <= 5; i++) {
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i,"user", "user", "medic" + i + "@example.com", "+54-11-0000-000" + i);
            insertTestMedic(jdbcTemplate, userId, "LIC00000" + i, "Specialty" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> page1 = medicDao.findAllPaginated(null, null, null, 1, 2);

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
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i,GENERIC_USER, GENERIC_USER, "medic" + i + "@example.com", "+54-11-0000-000" + i);
            insertTestMedic(jdbcTemplate, userId, "LIC00000" + i, "Specialty" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> page2 = medicDao.findAllPaginated(null, null, null, 2, 2);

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
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i,GENERIC_USER, GENERIC_USER, "medic" + i + "@example.com", "+54-11-0000-000" + i);
            insertTestMedic(jdbcTemplate, userId, "LIC00000" + i, "Specialty" + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> page3 = medicDao.findAllPaginated(null, null, null, 3, 2);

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
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i,GENERIC_USER, GENERIC_USER, "medic" + i + "@example.com", "+54-11-0000-000" + i);
            String specialty = (i <= 5) ? SPECIALTY : TEST_SPECIALTY_NEUROLOGY;
            insertTestMedic(jdbcTemplate, userId, "LIC00000" + i, specialty);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> page1 = medicDao.findAllPaginated(null, SPECIALTY, null, 1, 2);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(2, page1.getItems().size());
        assertEquals(5, page1.getTotalItems());
        assertEquals(3, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
        assertTrue(page1.getItems().stream().allMatch(m -> SPECIALTY.equals(m.getSpecialty())));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage2(){
        // 1. Precondiciones
        for (int i = 1; i <= 7; i++) {
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i,GENERIC_USER, GENERIC_USER, "medic" + i + "@example.com", "+54-11-0000-000" + i);
            String specialty = (i <= 5) ? SPECIALTY : TEST_SPECIALTY_NEUROLOGY;
            insertTestMedic(jdbcTemplate, userId, "LIC00000" + i, specialty);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> page2 = medicDao.findAllPaginated(null, SPECIALTY, null, 2, 2);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(2, page2.getItems().size());
        assertEquals(5, page2.getTotalItems());
        assertEquals(3, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
        assertTrue(page2.getItems().stream().allMatch(m -> SPECIALTY.equals(m.getSpecialty())));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage3LastPage(){
        // 1. Precondiciones
        for (int i = 1; i <= 7; i++) {
            UUID userId = insertTestUser(jdbcTemplate, "DNI000000" + i,GENERIC_USER, GENERIC_USER, "medic" + i + "@example.com", "+54-11-0000-000" + i);
            String specialty = (i <= 5) ? SPECIALTY : TEST_SPECIALTY_NEUROLOGY;
            insertTestMedic(jdbcTemplate, userId, "LIC00000" + i, specialty);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> page3 = medicDao.findAllPaginated(null, SPECIALTY, null, 3, 2);

        // 3. Postcondiciones
        assertNotNull(page3);
        assertEquals(1, page3.getItems().size());
        assertEquals(5, page3.getTotalItems());
        assertEquals(3, page3.getTotalPages());
        assertEquals(3, page3.getCurrentPage());
        assertTrue(page3.getItems().stream().allMatch(m -> SPECIALTY.equals(m.getSpecialty())));
    }

}
