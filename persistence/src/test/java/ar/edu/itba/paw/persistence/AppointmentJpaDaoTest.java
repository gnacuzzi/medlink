package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PaginatedResult;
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
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.UUID;
import java.time.temporal.ChronoUnit;

import static ar.edu.itba.paw.persistence.TestUtils.*;
import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class AppointmentJpaDaoTest {

    private static final String AFFILIATE_NUMBER = "AFF123456";
    private static final String COVERAGE_NAME = "HealthPlus";
    private static final String SPECIALTY = "Cardiology";
    private static final String REASON = "Follow-up";

    private static final String PATIENT_EMAIL = "marie@example.com";

    private static final String UPDATED_REASON = "Updated reason";

    private static final String PATIENT2_AFFILIATE = "AFF654321";

    private static final String LICENSE_123456 = "MED123456";

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AppointmentDao appointmentDao;

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private DataSource ds;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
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

    private UUID getMedicId2() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT m.id FROM medics m JOIN users u ON m.user_id = u.id WHERE u.email = ?",
                        String.class,
                        "carlos@example.com"
                )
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

    private UUID getPatientId2() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT p.id FROM patients p JOIN users u ON p.user_id = u.id WHERE u.email = ?",
                        String.class,
                        "luis@example.com"
                )
        );
    }

    private UUID getAppointmentId() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT a.id FROM appointments a JOIN medics m ON a.medic_id = m.id JOIN users u1 ON m.user_id = u1.id JOIN patients p ON a.patient_id = p.id JOIN users u2 ON p.user_id = u2.id WHERE u1.email = ? AND u2.email = ?",
                        String.class,
                        "albert@example.com",
                        "marie@example.com"
                )
        );
    }

    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId = getPatientId1();

        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);

        // 2. Ejercitar la class under test
        Appointment appointment = appointmentDao.create(medicId, patientId, appointmentAt, REASON);
        em.flush();

        //3. Postcondiciones
        assertNotNull(appointment);
        TestUtils.assertRowCount(jdbcTemplate, 1, "appointments", "id = ?", appointment.getId());
        assertEquals(medicId, appointment.getMedic().getId());
        assertEquals(patientId, appointment.getPatient().getId());
        assertEquals(appointmentAt, appointment.getAppointmentAt());
        assertEquals(REASON, appointment.getReason());

        TestUtils.assertRowCount(jdbcTemplate, 1, "appointments",
                "id = ? AND medic_id = ? AND patient_id = ? AND reason = ?",
                appointment.getId(), medicId, patientId, REASON);
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        UUID appointmentId = getAppointmentId();

        // 2. Ejercitar la class under test
        appointmentDao.delete(appointmentId);
        em.flush();

        // 3. Postcondiciones
        TestUtils.assertRowCount(jdbcTemplate, 0, "appointments", "id = ?", appointmentId);
    }

    @Rollback
    @Test
    public void testHasConflictingAppointment(){
        // 1. Precondiciones
        UUID medicId = getAppointmentId();

        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);

        // 2. Ejercitar la class under test
        boolean hasConflict = appointmentDao.hasConflictingAppointment(medicId, appointmentAt, null);

        //3. Postcondiciones
        assertFalse(hasConflict);
    }

    @Rollback
    @Test
    public void testHasConflictingAppointmentExcludingItself(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        LocalDateTime appointmentAt = LocalDateTime.of(2025, 10, 26, 10, 0);
        UUID appointmentId = getAppointmentId();

        // 2. Ejercitar la class under test
        boolean hasConflictExcludingItself = appointmentDao.hasConflictingAppointment(medicId, appointmentAt, appointmentId);

        //3. Postcondiciones
        assertFalse(hasConflictExcludingItself);
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
       UUID appointmentId = getAppointmentId();
       UUID medicId = getMedicId1();
       UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        Optional<Appointment> foundAppointmentOpt = appointmentDao.findById(appointmentId);

        // 3. Postcondiciones
        assertTrue(foundAppointmentOpt.isPresent());
        Appointment foundAppointment = foundAppointmentOpt.get();
        assertEquals(appointmentId, foundAppointment.getId());
        assertEquals(medicId, foundAppointment.getMedic().getId());
        assertEquals(patientId, foundAppointment.getPatient().getId());
        assertEquals(REASON, foundAppointment.getReason());
    }

    @Rollback
    @Test
    public void detailLoadsBothParticipantsWithoutAnOpenSession() {
        Appointment appointment = appointmentDao.findDetailById(getAppointmentId()).orElseThrow();
        TestTransaction.end();

        assertEquals(List.of("Albert", "Einstein"),
                List.of(appointment.getMedic().getFirstName(), appointment.getMedic().getLastName()));
        assertEquals(List.of("Marie", "Curie"),
                List.of(appointment.getPatient().getFirstName(), appointment.getPatient().getLastName()));
    }

    @Rollback
    @Test
    public void testFindByMedic(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentDao.findAll(medicId, null, null, null, true,1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.getItems().stream().allMatch(a -> a.getMedic().getId().equals(medicId)));
    }

    @Rollback
    @Test
    public void testFindByPatient(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentDao.findAll(null, patientId, null, null, true,1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.getItems().stream().allMatch(a -> a.getPatient().getId().equals(patientId)));
    }

    @Rollback
    @Test
    public void testFindByMedicAndPatient(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentDao.findAll(medicId, patientId, null, null, true,1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        Appointment appointment = result.getItems().get(0);
        assertEquals(medicId, appointment.getMedic().getId());
        assertEquals(patientId, appointment.getPatient().getId());
    }

    @Rollback
    @Test
    public void testFindByStartDate(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        LocalDateTime startDate = LocalDateTime.of(2025, 10, 26, 0, 0);

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentDao.findAll(medicId, null, startDate, null, true, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.getItems().stream().allMatch(a -> a.getAppointmentAt().isAfter(startDate) || a.getAppointmentAt().isEqual(startDate)));
    }

    @Rollback
    @Test
    public void testFindByEndDate(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        LocalDateTime endDate = LocalDateTime.of(2025, 10, 26, 23, 0);

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentDao.findAll(medicId, null, null, endDate, true, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertTrue(result.getItems().stream().allMatch(a -> a.getAppointmentAt().isBefore(endDate) || a.getAppointmentAt().isEqual(endDate)));
    }

    @Rollback
    @Test
    public void testFindInRangeReturnsActiveAppointments() {
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        LocalDateTime from = LocalDateTime.of(2025, 10, 25, 0, 0);
        LocalDateTime to = LocalDateTime.of(2025, 10, 31, 23, 59);

        // 2. Ejercitar la clase bajo prueba
        List<Appointment> result = appointmentDao.findInRange(medicId, null, from, to, false);

        // 3. Postcondiciones
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(appointment -> appointment.getMedic().getId().equals(medicId)));
    }

    @Rollback
    @Test
    public void testFindInRangeReturnsEmptyOutsideRange() {
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        LocalDateTime from = LocalDateTime.of(2035, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2035, 1, 2, 23, 59);

        // 2. Ejercitar la clase bajo prueba
        List<Appointment> result = appointmentDao.findInRange(medicId, null, from, to, false);

        // 3. Postcondiciones
        assertTrue(result.isEmpty());
    }

    @Rollback
    @Test
    public void testFindAll(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentDao.findAll(null, null, null, null, true, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(5, result.getItems().size());
    }

    @Rollback
    @Test
    public void testHasNoConflictingAppointment(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        LocalDateTime differentTime = LocalDateTime.of(2025, 10, 29, 23, 0);

        // 2. Ejercitar la class under test
        boolean hasConflict = appointmentDao.hasConflictingAppointment(medicId, differentTime, null);

        //3. Postcondiciones
        assertFalse(hasConflict);
    }


    @Rollback
    @Test
    public void testFindMedicsByPatientPatientId(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();
        UUID medicId1 = getMedicId1();
        UUID medicId2 = getMedicId2();

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> result = appointmentDao.findMedicsByPatient(patientId, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        List<UUID> foundMedicIds = result.getItems().stream()
                .map(medic -> medic.getId())
                .collect(java.util.stream.Collectors.toList());

        assertTrue(foundMedicIds.contains(medicId1));
        assertTrue(foundMedicIds.contains(medicId2));
        assertTrue(result.getItems().stream().anyMatch(m -> m.getSpecialty().equals(SPECIALTY)));
    }

    @Rollback
    @Test
    public void testFindMedicsByPatientSpecialty(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();
        UUID medicId2 = getMedicId2();

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> cardiologyResult = appointmentDao.findMedicsByPatient(patientId, "Cardiology", null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(cardiologyResult);
        assertEquals(2, cardiologyResult.getItems().size());
        assertEquals("Cardiology", cardiologyResult.getItems().get(0).getSpecialty());

    }

    @Rollback
    @Test
    public void testFindMedicsByPatientLicenseNumber(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();
        UUID medicId1 = getMedicId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> license1Result = appointmentDao.findMedicsByPatient(patientId, null, LICENSE_123456, 1, 10);

        // 3. Postcondiciones
        assertNotNull(license1Result);
        assertEquals(1, license1Result.getItems().size());
        assertEquals(LICENSE_123456, license1Result.getItems().get(0).getLicenseNumber());
        assertEquals(medicId1, license1Result.getItems().get(0).getId());

    }

    @Rollback
    @Test
    public void testFindPatientsByMedicMedicId(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId1 = getPatientId1();
        UUID patientId2 = getPatientId2();


        // 2. Ejercitar la class under test
        PaginatedResult<Patient> result = appointmentDao.findPatientsByMedic(medicId, null, null, null, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());

        List<UUID> foundPatientIds = result.getItems().stream()
                .map(patient -> patient.getId())
                .collect(java.util.stream.Collectors.toList());

        assertTrue(foundPatientIds.contains(patientId1));
        assertTrue(foundPatientIds.contains(patientId2));

        assertTrue(result.getItems().stream().anyMatch(p -> p.getAffiliateNumber().equals(AFFILIATE_NUMBER)));
        assertTrue(result.getItems().stream().anyMatch(p -> p.getAffiliateNumber().equals(PATIENT2_AFFILIATE)));
    }

    @Rollback
    @Test
    public void testFindPatientsByMedicAffiliateNumber(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId1 = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> affiliate1Result = appointmentDao.findPatientsByMedic(medicId, null, AFFILIATE_NUMBER, null, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(affiliate1Result);
        assertEquals(1, affiliate1Result.getItems().size());
        assertEquals(AFFILIATE_NUMBER, affiliate1Result.getItems().get(0).getAffiliateNumber());
        assertEquals(patientId1, affiliate1Result.getItems().get(0).getId());

    }

    @Rollback
    @Test
    public void testFindPatientsByMedicIdNumber(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId1 = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> idNumber1Result = appointmentDao.findPatientsByMedic(medicId, null, null, "DNI2345678", null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(idNumber1Result);
        assertEquals(1, idNumber1Result.getItems().size());
        assertEquals("DNI2345678", idNumber1Result.getItems().get(0).getUser().getIdNumber());
        assertEquals(patientId1, idNumber1Result.getItems().get(0).getId());

    }

    @Rollback
    @Test
    public void testFindPatientsByMedicCoverageName(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId1 = getPatientId2();

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> healthPlusResult = appointmentDao.findPatientsByMedic(medicId, null, null, null, COVERAGE_NAME, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(healthPlusResult);
        assertEquals(2, healthPlusResult.getItems().size());
        assertEquals(COVERAGE_NAME, healthPlusResult.getItems().get(0).getCoverageName());
    }

    @Rollback
    @Test
    public void testFindAppointmentsWithMultipleFilters(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId = getPatientId1();

        LocalDateTime targetDate = LocalDateTime.of(2025, 10, 26, 10, 0);
        LocalDateTime startDate = LocalDateTime.of(2025, 10, 25, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2025, 10, 27, 23, 0);

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentDao.findAll(medicId, patientId, startDate, endDate, false, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        Appointment appointment = result.getItems().get(0);
        assertEquals(medicId, appointment.getMedic().getId());
        assertEquals(patientId, appointment.getPatient().getId());
        assertEquals(targetDate, appointment.getAppointmentAt());
        assertEquals(REASON, appointment.getReason());
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> page1 = appointmentDao.findAll(medicId, null, null, null, false, 1, 1);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(1, page1.getItems().size());
        assertEquals(2, page1.getTotalItems());
        assertEquals(2, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
    }

    @Rollback
    @Test
    public void testPaginationPage2(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> page2 = appointmentDao.findAll(medicId, null, null, null, false, 2, 1);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(1, page2.getItems().size());
        assertEquals(2, page2.getTotalItems());
        assertEquals(2, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
    }

    @Rollback
    @Test
    public void testOrderingAscending(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        LocalDateTime secondDate = LocalDateTime.of(2025, 10, 30, 15, 30);
        LocalDateTime firstDate = LocalDateTime.of(2025, 10, 26, 10, 0);

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> ascendingResult = appointmentDao.findAll(medicId, null, null, null, false, 1, 10);

        // 3. Postcondiciones
        assertNotNull(ascendingResult);
        assertEquals(2, ascendingResult.getItems().size());
        List<Appointment> ascendingAppointments = ascendingResult.getItems();
        assertTrue("First appointment should be earliest",
                ascendingAppointments.get(0).getAppointmentAt().isBefore(ascendingAppointments.get(1).getAppointmentAt()));

        assertEquals(firstDate, ascendingAppointments.get(0).getAppointmentAt());
        assertEquals(secondDate, ascendingAppointments.get(1).getAppointmentAt());
    }

    @Rollback
    @Test
    public void testOrderingDescending(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        LocalDateTime firstDate = LocalDateTime.of(2025, 10, 30, 15, 30);
        LocalDateTime secondDate = LocalDateTime.of(2025, 10, 26, 10, 0);

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> descendingResult = appointmentDao.findAll(medicId, null, null, null, true, 1, 10);

        // 3. Postcondiciones
        assertNotNull(descendingResult);
        assertEquals(2, descendingResult.getItems().size());
        List<Appointment> descendingAppointments = descendingResult.getItems();
        assertTrue("First appointment should be latest in descending",
                descendingAppointments.get(0).getAppointmentAt().isAfter(descendingAppointments.get(1).getAppointmentAt()));

        assertEquals(secondDate, descendingAppointments.get(1).getAppointmentAt());
        assertEquals(firstDate, descendingAppointments.get(0).getAppointmentAt());
    }

    @Rollback
    @Test
    public void testIsOwnedByPatientUsernameSuccess(){
        // 1. Precondiciones
        UUID appointmentId = getAppointmentId();

        // 2. Ejercitar la class under test
        boolean isOwned = appointmentDao.isOwnedByPatientUsername(appointmentId, PATIENT_EMAIL);

        //3. Postcondiciones
        assertTrue(isOwned);
    }

    @Rollback
    @Test
    public void testIsOwnedByPatientUsernameInvalid(){
        // 1. Precondiciones - use existing fixture appointment
        UUID appointmentId = getAppointmentId();

        String wrongUsername = "wrong@example.com";

        // 2. Ejercitar la class under test
        boolean isOwned = appointmentDao.isOwnedByPatientUsername(appointmentId, wrongUsername);

        //3. Postcondiciones
        assertFalse(isOwned);
    }

    @Rollback
    @Test
    public void testIsOwnedByMedicUsernameSuccess(){
        // 1. Precondiciones
        UUID appointmentId = getAppointmentId();

        // 2. Ejercitar la class under test
        boolean isOwned = appointmentDao.isOwnedByMedicUsername(appointmentId, "albert@example.com");

        //3. Postcondiciones
        assertTrue(isOwned);
    }

    @Rollback
    @Test
    public void testIsOwnedByMedicUsernameInvalid(){
        // 1. Precondiciones
        UUID appointmentId = getAppointmentId();

        String wrongUsername = "wrong@example.com";

        // 2. Ejercitar la class under test
        boolean isOwned = appointmentDao.isOwnedByMedicUsername(appointmentId, wrongUsername);

        //3. Postcondiciones
        assertFalse(isOwned);
    }

    @Rollback
    @Test
    public void testHasAppointmentBetweenMedicAndPatientSuccess(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        boolean hasAppointment = appointmentDao.hasAppointmentBetweenMedicAndPatient(patientId, "albert@example.com");

        //3. Postcondiciones
        assertTrue(hasAppointment);
    }

    @Rollback
    @Test
    public void testHasAppointmentBetweenMedicAndPatientInvalid(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        String wrongMedicUsername = "wrongmedic@example.com";

        // 2. Ejercitar la class under test
        boolean hasAppointment = appointmentDao.hasAppointmentBetweenMedicAndPatient(patientId, wrongMedicUsername);

        //3. Postcondiciones
        assertFalse(hasAppointment);
    }

    @Rollback
    @Test
    public void testCountPendingAppointmentsByMedicSuccess(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId = getPatientId1();

        LocalDateTime futureDate1 = LocalDateTime.now().plusDays(1);
        LocalDateTime futureDate2 = LocalDateTime.now().plusDays(2);
        LocalDateTime futureDate3 = LocalDateTime.now().plusDays(3);

        insertTestAppointment(jdbcTemplate, medicId, patientId, futureDate1, "Future appointment 1");
        insertTestAppointment(jdbcTemplate, medicId, patientId, futureDate2, "Future appointment 2");
        insertTestAppointment(jdbcTemplate, medicId, patientId, futureDate3, "Future appointment 3");

        // 2. Ejercitar la class under test
        long pendingCount = appointmentDao.countPendingAppointmentsByMedic(medicId);

        // 3. Postcondiciones
        assertEquals(3, pendingCount);
    }

    @Rollback
    @Test
    public void testCountPendingAppointmentsByMedicNone(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId = getPatientId1();

        LocalDateTime pastDate1 = LocalDateTime.now().minusDays(1);
        LocalDateTime pastDate2 = LocalDateTime.now().minusDays(2);

        insertTestAppointment(jdbcTemplate, medicId, patientId, pastDate1, "Past appointment 1");
        insertTestAppointment(jdbcTemplate, medicId, patientId, pastDate2, "Past appointment 2");

        // 2. Ejercitar la class under test
        long pendingCount = appointmentDao.countPendingAppointmentsByMedic(medicId);

        // 3. Postcondiciones
        assertEquals(0, pendingCount);
    }

    @Rollback
    @Test
    public void testCountPendingAppointmentsByPatientSuccess(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId = getPatientId1();

        LocalDateTime futureDate1 = LocalDateTime.now().plusDays(1);
        LocalDateTime futureDate2 = LocalDateTime.now().plusDays(2);

        insertTestAppointment(jdbcTemplate, medicId, patientId, futureDate1, "Future appointment 1");
        insertTestAppointment(jdbcTemplate, medicId, patientId, futureDate2, "Future appointment 2");

        // 2. Ejercitar la class under test
        long pendingCount = appointmentDao.countPendingAppointmentsByPatient(patientId);

        // 3. Postcondiciones
        assertEquals(2, pendingCount);
    }

    @Rollback
    @Test
    public void testCountPendingAppointmentsByPatientNone(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        UUID patientId = getPatientId1();

        LocalDateTime pastDate = LocalDateTime.now().minusDays(1);
        insertTestAppointment(jdbcTemplate, medicId, patientId, pastDate, "Past appointment");

        // 2. Ejercitar la class under test
        long pendingCount = appointmentDao.countPendingAppointmentsByPatient(patientId);

        // 3. Postcondiciones
        assertEquals(0, pendingCount);
    }

    @Rollback
    @Test
    public void testCountUniqueMedicsByPatientSuccess(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        long uniqueMedicsCount = appointmentDao.countUniqueMedicsByPatient(patientId);

        // 3. Postcondiciones
        assertEquals(2, uniqueMedicsCount);
    }

    @Rollback
    @Test
    public void testCountUniqueMedicsByPatientNone(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();


        // 2. Ejercitar la class under test
        long uniqueMedicsCount = appointmentDao.countUniqueMedicsByPatient(patientId);

        // 3. Postcondiciones
        assertEquals(0, uniqueMedicsCount);
    }

    @Rollback
    @Test
    public void testCountUniquePatientsByMedicSuccess(){
        // 1. Precondiciones
        UUID medicId = getMedicId1();

        // 2. Ejercitar la class under test
        long uniquePatientsCount = appointmentDao.countUniquePatientsByMedic(medicId);

        // 3. Postcondiciones
        assertEquals(2, uniquePatientsCount);
    }

    @Rollback
    @Test
    public void testCountUniquePatientsByMedicNone(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        long uniquePatientsCount = appointmentDao.countUniquePatientsByMedic(medicId);

        // 3. Postcondiciones
        assertEquals(0, uniquePatientsCount);
    }

    @Test
    public void testFindAllLoadsMedicAndPatientNamesInBoundedQueries() {
        long singleItemQueries = countStatements(em, () ->
                appointmentNames(appointmentDao.findAll(null, null, null, null, true, 1, 1)));
        long fullPageQueries = countStatements(em, () ->
                appointmentNames(appointmentDao.findAll(null, null, null, null, true, 1, 10)));

        assertTrue(appointmentDao.findAll(null, null, null, null, true, 1, 10).getItems().size() > 2);
        assertEquals(singleItemQueries, fullPageQueries);
    }

    @Test
    public void testFindMedicsByPatientLoadsNamesInBoundedQueries() {
        UUID patientId = getPatientId1();
        long singleItemQueries = countStatements(em, () ->
                medicNames(appointmentDao.findMedicsByPatient(patientId, null, null, 1, 1)));
        long fullPageQueries = countStatements(em, () ->
                medicNames(appointmentDao.findMedicsByPatient(patientId, null, null, 1, 10)));

        assertTrue(appointmentDao.findMedicsByPatient(patientId, null, null, 1, 10).getItems().size() > 1);
        assertEquals(singleItemQueries, fullPageQueries);
    }

    @Test
    public void testFindPatientsByMedicLoadsNamesInBoundedQueries() {
        UUID medicId = getMedicId1();
        long singleItemQueries = countStatements(em, () ->
                patientNames(appointmentDao.findPatientsByMedic(medicId, null, null, null, null, null, 1, 1)));
        long fullPageQueries = countStatements(em, () ->
                patientNames(appointmentDao.findPatientsByMedic(medicId, null, null, null, null, null, 1, 10)));

        assertTrue(appointmentDao.findPatientsByMedic(medicId, null, null, null, null, null, 1, 10).getItems().size() > 1);
        assertEquals(singleItemQueries, fullPageQueries);
    }

    private List<String> appointmentNames(PaginatedResult<Appointment> result) {
        return result.getItems().stream()
                .map(a -> a.getMedic().getFirstName() + " " + a.getPatient().getFirstName())
                .toList();
    }

    private List<String> medicNames(PaginatedResult<Medic> result) {
        return result.getItems().stream().map(m -> m.getFirstName() + " " + m.getLastName()).toList();
    }

    private List<String> patientNames(PaginatedResult<Patient> result) {
        return result.getItems().stream().map(p -> p.getFirstName() + " " + p.getLastName()).toList();
    }

    @Test
    public void testFindPatientsByMedicFiltersByName() {
        UUID medicId = getMedicId1();

        PaginatedResult<Patient> result = appointmentDao.findPatientsByMedic(medicId, "luis", null, null, null, null, 1, 10);

        assertEquals(1, result.getItems().size());
        assertEquals("Luis", result.getItems().get(0).getFirstName());
    }

    @Test
    public void testFindPatientsByMedicNameDoesNotMatchOtherMedicsPatients() {
        UUID medicId = getMedicId1();

        PaginatedResult<Patient> result = appointmentDao.findPatientsByMedic(medicId, "sofia", null, null, null, null, 1, 10);

        assertTrue(result.getItems().isEmpty());
    }
}
