package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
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
import org.springframework.transaction.annotation.Transactional;
import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.*;
import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class AppointmentJdbcDaoTest {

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
    private static final String LICENSE_NUMBER = "MED123456";
    private static final String SPECIALTY = "Cardiology";
    private static final String REASON = "Reason";

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AppointmentJdbcDao appointmentJdbcDao;

    @Autowired
    private DataSource ds;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }



    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);

        // 2. Ejercitar la class under test
        Appointment appointment = appointmentJdbcDao.create(medicId, patientId, appointmentAt, REASON);

        //3. Postcondiciones
        assertNotNull(appointment);
        assertEquals(medicId, appointment.getMedic().getId());
        assertEquals(patientId, appointment.getPatient().getId());
        assertEquals(appointmentAt, appointment.getAppointmentAt());
        assertEquals(REASON, appointment.getReason());
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, appointmentAt, REASON);

        // 2. Ejercitar la class under test
        appointmentJdbcDao.delete(appointmentId);

        // 3. Postcondiciones
        try {
            Appointment deletedAppointment = appointmentJdbcDao.findById(appointmentId);
            fail("Expected appointment to be deleted");
        } catch (Exception e) {
        }
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, appointmentAt, REASON);
        
        Appointment appointment = appointmentJdbcDao.findById(appointmentId);
        LocalDateTime newAppointmentAt = LocalDateTime.now().plusDays(2);
        String newReason = "Updated reason";
        appointment.setAppointmentAt(newAppointmentAt);
        appointment.setReason(newReason);

        // 2. Ejercitar la class under test
        Appointment updatedAppointment = appointmentJdbcDao.update(appointment);

        // 3. Postcondiciones
        assertNotNull(updatedAppointment);
        assertEquals(appointmentId, updatedAppointment.getId());
        assertEquals(newAppointmentAt, updatedAppointment.getAppointmentAt());
        assertEquals(newReason, updatedAppointment.getReason());
    }

    @Rollback
    @Test
    public void testHasConflictingAppointment(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        insertTestAppointment(jdbcTemplate, medicId, patientId, appointmentAt, REASON);

        // 2. Ejercitar la class under test
        boolean hasConflict = appointmentJdbcDao.hasConflictingAppointment(medicId, appointmentAt, null);

        //3. Postcondiciones
        assertFalse(hasConflict);
    }

    @Rollback
    @Test
    public void testHasConflictingAppointmentExcludingItself(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, appointmentAt, REASON);

        // 2. Ejercitar la class under test
        boolean hasConflictExcludingItself = appointmentJdbcDao.hasConflictingAppointment(medicId, appointmentAt, appointmentId);

        //3. Postcondiciones
        assertFalse(hasConflictExcludingItself);
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, appointmentAt, REASON);

        // 2. Ejercitar la class under test
        Appointment foundAppointment = appointmentJdbcDao.findById(appointmentId);

        // 3. Postcondiciones
        assertNotNull(foundAppointment);
        assertEquals(appointmentId, foundAppointment.getId());
        assertEquals(medicId, foundAppointment.getMedic().getId());
        assertEquals(patientId, foundAppointment.getPatient().getId());
        assertEquals(REASON, foundAppointment.getReason());
    }

    @Rollback
    @Test
    public void testFindByMedic(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId1 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient1@example.com","+54-11-5555-1111");
        UUID patientId1 = insertTestPatient(jdbcTemplate, patientUserId1, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        UUID patientUserId2 = insertTestUser(jdbcTemplate, "DNI7654322", FIRST, LAST, "patient2@example.com", "+54-11-5555-3111");
        UUID patientId2 = insertTestPatient(jdbcTemplate, patientUserId2, "AFF654321", "MediCare", "Basic");
        
        LocalDateTime appointmentAt1 = LocalDateTime.now().plusDays(1);
        LocalDateTime appointmentAt2 = LocalDateTime.now().plusDays(2);
        insertTestAppointment(jdbcTemplate, medicId, patientId1, appointmentAt1, REASON);
        insertTestAppointment(jdbcTemplate, medicId, patientId2, appointmentAt2, REASON);

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentJdbcDao.findAll(medicId, null, null, null, true,1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.getItems().stream().allMatch(a -> a.getMedic().getId().equals(medicId)));
    }

    @Rollback
    @Test
    public void testFindByPatient(){
        // 1. Precondiciones
        UUID userId1 = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(jdbcTemplate, userId1, LICENSE_NUMBER, SPECIALTY);
        UUID userId2 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "medic2@example.com","+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(jdbcTemplate, userId2, "MED654321", "Dermatology");
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654322", FIRST, LAST, "patient@example.com","+54-11-5555-1311");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);

        LocalDateTime appointmentAt1 = LocalDateTime.now().plusDays(1);
        LocalDateTime appointmentAt2 = LocalDateTime.now().plusDays(2);
        insertTestAppointment(jdbcTemplate, medicId1, patientId, appointmentAt1, REASON);
        insertTestAppointment(jdbcTemplate, medicId2, patientId, appointmentAt2, REASON);

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentJdbcDao.findAll(null, patientId, null, null, true,1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.getItems().stream().allMatch(a -> a.getPatient().getId().equals(patientId)));
    }

    @Rollback
    @Test
    public void testFindByMedicAndPatient(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        insertTestAppointment(jdbcTemplate, medicId, patientId, appointmentAt, REASON);
        
        UUID otherPatientUserId = insertTestUser(jdbcTemplate, "DNI7654322",  FIRST, LAST,"other@example.com", "+54-11-5585-1111");
        UUID otherPatientId = insertTestPatient(jdbcTemplate, otherPatientUserId, "AFF999999", "OtherCare", "Standard");
        insertTestAppointment(jdbcTemplate, medicId, otherPatientId, LocalDateTime.now().plusDays(2), REASON);

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentJdbcDao.findAll(medicId, patientId, null, null, true,1, 10);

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
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime targetDate = LocalDateTime.of(2025, 10, 15, 10, 0);
        LocalDateTime beforeDate = LocalDateTime.of(2025, 10, 14, 10, 0);
        LocalDateTime afterDate = LocalDateTime.of(2025, 10, 16, 10, 0);
        
        insertTestAppointment(jdbcTemplate, medicId, patientId, beforeDate, "Before");
        insertTestAppointment(jdbcTemplate, medicId, patientId, targetDate, "Target");
        insertTestAppointment(jdbcTemplate, medicId, patientId, afterDate, "After");

        // 2. Ejercitar la class under test
        LocalDateTime startDate = LocalDateTime.of(2025, 10, 15, 0, 0);
        PaginatedResult<Appointment> result = appointmentJdbcDao.findAll(medicId, null, startDate, null, true, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.getItems().stream().allMatch(a -> a.getAppointmentAt().isAfter(startDate) || a.getAppointmentAt().isEqual(startDate)));
    }

    @Rollback
    @Test
    public void testFindByEndDate(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime targetDate = LocalDateTime.of(2025, 10, 15, 10, 0);
        LocalDateTime beforeDate = LocalDateTime.of(2025, 10, 14, 10, 0);
        LocalDateTime afterDate = LocalDateTime.of(2025, 10, 16, 10, 0);
        
        insertTestAppointment(jdbcTemplate, medicId, patientId, beforeDate, "Before");
        insertTestAppointment(jdbcTemplate, medicId, patientId, targetDate, "Target");
        insertTestAppointment(jdbcTemplate, medicId, patientId, afterDate, "After");

        // 2. Ejercitar la class under test
        LocalDateTime endDate = LocalDateTime.of(2025, 10, 15, 23, 59);
        PaginatedResult<Appointment> result = appointmentJdbcDao.findAll(medicId, null, null, endDate, true, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.getItems().stream().allMatch(a -> a.getAppointmentAt().isBefore(endDate) || a.getAppointmentAt().isEqual(endDate)));
    }

    @Rollback
    @Test
    public void testFindAll(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime appointmentAt1 = LocalDateTime.now().plusDays(1);
        LocalDateTime appointmentAt2 = LocalDateTime.now().plusDays(2);
        insertTestAppointment(jdbcTemplate, medicId, patientId, appointmentAt1, REASON);
        insertTestAppointment(jdbcTemplate, medicId, patientId, appointmentAt2, REASON);

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentJdbcDao.findAll(null, null, null, null, true, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
    }

    @Rollback
    @Test
    public void testHasNoConflictingAppointment(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        insertTestAppointment(jdbcTemplate, medicId, patientId, appointmentAt, REASON);

        // 2. Ejercitar la class under test
        LocalDateTime differentTime = appointmentAt.plusHours(2);
        boolean hasConflict = appointmentJdbcDao.hasConflictingAppointment(medicId, differentTime, null);

        //3. Postcondiciones
        assertFalse(hasConflict);
    }


    @Rollback
    @Test
    public void testFindMedicsByPatientPatientId(){
        // 1. Precondiciones
        UUID medicUserId1 = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(jdbcTemplate, medicUserId1, LICENSE_NUMBER, SPECIALTY);
        
        UUID medicUserId2 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "medic2@example.com", "+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(jdbcTemplate, medicUserId2, "MED654321", "Dermatology");
        
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI9876543", FIRST, LAST, "patient@example.com", "+54-11-5555-3333");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        insertTestAppointment(jdbcTemplate, medicId1, patientId, LocalDateTime.now().plusDays(1), "Cardiology appointment");
        insertTestAppointment(jdbcTemplate, medicId2, patientId, LocalDateTime.now().plusDays(2), "Dermatology appointment");
        
        UUID otherPatientUserId = insertTestUser(jdbcTemplate, "DNI1111111", FIRST, LAST,"other@example.com", "+54-11-5555-4444");
        UUID otherPatientId = insertTestPatient(jdbcTemplate, otherPatientUserId, "AFF999999", "OtherCare", "Basic");
        insertTestAppointment(jdbcTemplate, medicId1, otherPatientId, LocalDateTime.now().plusDays(3), "Other patient appointment");

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> result = appointmentJdbcDao.findMedicsByPatient(patientId, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        List<UUID> foundMedicIds = result.getItems().stream()
                .map(medic -> medic.getId())
                .collect(java.util.stream.Collectors.toList());
        
        assertTrue(foundMedicIds.contains(medicId1));
        assertTrue(foundMedicIds.contains(medicId2));
        assertTrue(result.getItems().stream().anyMatch(m -> m.getSpecialty().equals(SPECIALTY)));
        assertTrue(result.getItems().stream().anyMatch(m -> m.getSpecialty().equals("Dermatology")));
    }

    @Rollback
    @Test
    public void testFindMedicsByPatientSpecialty(){
        // 1. Precondiciones
        UUID medicUserId1 = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(jdbcTemplate, medicUserId1, LICENSE_NUMBER, "Cardiology");
        
        UUID medicUserId2 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "medic2@example.com", "+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(jdbcTemplate, medicUserId2, "MED654321", "Dermatology");
        
        UUID medicUserId3 = insertTestUser(jdbcTemplate, "DNI7654322", FIRST, LAST, "medic3@example.com", "+54-11-5555-2222");
        UUID medicId3 = insertTestMedic(jdbcTemplate, medicUserId3, "MED654322", "Neurology");
        
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI9876543", FIRST, LAST, "patient@example.com", "+54-11-5555-3333");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        insertTestAppointment(jdbcTemplate, medicId1, patientId, LocalDateTime.now().plusDays(1), "Cardiology appointment");
        insertTestAppointment(jdbcTemplate, medicId2, patientId, LocalDateTime.now().plusDays(2), "Dermatology appointment");
        insertTestAppointment(jdbcTemplate, medicId3, patientId, LocalDateTime.now().plusDays(3), "Neurology appointment");

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> cardiologyResult = appointmentJdbcDao.findMedicsByPatient(patientId, "Cardiology", null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(cardiologyResult);
        assertEquals(1, cardiologyResult.getItems().size());
        assertEquals("Cardiology", cardiologyResult.getItems().get(0).getSpecialty());
        assertEquals(medicId1, cardiologyResult.getItems().get(0).getId());
        
    }

    @Rollback
    @Test
    public void testFindMedicsByPatientLicenseNumber(){
        // 1. Precondiciones
        UUID medicUserId1 = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(jdbcTemplate, medicUserId1, "MED123456", SPECIALTY);
        
        UUID medicUserId2 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "medic2@example.com", "+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(jdbcTemplate, medicUserId2, "MED654321", "Dermatology");
        
        UUID medicUserId3 = insertTestUser(jdbcTemplate, "DNI7654322", FIRST, LAST, "medic3@example.com", "+54-11-5555-2222");
        UUID medicId3 = insertTestMedic(jdbcTemplate, medicUserId3, "MED999999", "Neurology");
        
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI9876543", FIRST, LAST, "patient@example.com", "+54-11-5555-3333");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        insertTestAppointment(jdbcTemplate, medicId1, patientId, LocalDateTime.now().plusDays(1), "First appointment");
        insertTestAppointment(jdbcTemplate, medicId2, patientId, LocalDateTime.now().plusDays(2), "Second appointment");
        insertTestAppointment(jdbcTemplate, medicId3, patientId, LocalDateTime.now().plusDays(3), "Third appointment");

        // 2. Ejercitar la class under test
        PaginatedResult<Medic> license1Result = appointmentJdbcDao.findMedicsByPatient(patientId, null, "MED123456", 1, 10);

        // 3. Postcondiciones
        assertNotNull(license1Result);
        assertEquals(1, license1Result.getItems().size());
        assertEquals("MED123456", license1Result.getItems().get(0).getLicenseNumber());
        assertEquals(medicId1, license1Result.getItems().get(0).getId());
        
    }

    @Rollback
    @Test
    public void testFindPatientsByMedicMedicId(){
        // 1. Precondiciones
        UUID medicUserId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, medicUserId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient1@example.com", "+54-11-5555-1111");
        UUID patientId1 = insertTestPatient(jdbcTemplate, patientUserId1, "AFF123456", "HealthPlus", "Premium");
        
        UUID patientUserId2 = insertTestUser(jdbcTemplate, "DNI7654322", FIRST, LAST, "patient2@example.com", "+54-11-5555-2222");
        UUID patientId2 = insertTestPatient(jdbcTemplate, patientUserId2, "AFF654321", "MediCare", "Basic");
        
        insertTestAppointment(jdbcTemplate, medicId, patientId1, LocalDateTime.now().plusDays(1), "Patient 1 appointment");
        insertTestAppointment(jdbcTemplate, medicId, patientId2, LocalDateTime.now().plusDays(2), "Patient 2 appointment");
        
        UUID otherMedicUserId = insertTestUser(jdbcTemplate, "DNI1111111", FIRST, LAST, "othermedic@example.com", "+54-11-5555-4444");
        UUID otherMedicId = insertTestMedic(jdbcTemplate, otherMedicUserId, "MED999999", "Dermatology");
        insertTestAppointment(jdbcTemplate, otherMedicId, patientId1, LocalDateTime.now().plusDays(3), "Other medic appointment");

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> result = appointmentJdbcDao.findPatientsByMedic(medicId, null, null, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        
        List<UUID> foundPatientIds = result.getItems().stream()
                .map(patient -> patient.getId())
                .collect(java.util.stream.Collectors.toList());
        
        assertTrue(foundPatientIds.contains(patientId1));
        assertTrue(foundPatientIds.contains(patientId2));
        
        assertTrue(result.getItems().stream().anyMatch(p -> p.getAffiliateNumber().equals("AFF123456")));
        assertTrue(result.getItems().stream().anyMatch(p -> p.getAffiliateNumber().equals("AFF654321")));
    }

    @Rollback
    @Test
    public void testFindPatientsByMedicAffiliateNumber(){
        // 1. Precondiciones
        UUID medicUserId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, medicUserId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient1@example.com", "+54-11-5555-1111");
        UUID patientId1 = insertTestPatient(jdbcTemplate, patientUserId1, "AFF123456", "HealthPlus", "Premium");
        
        UUID patientUserId2 = insertTestUser(jdbcTemplate, "DNI7654322", FIRST, LAST, "patient2@example.com", "+54-11-5555-2222");
        UUID patientId2 = insertTestPatient(jdbcTemplate, patientUserId2, "AFF654321", "MediCare", "Basic");
        
        UUID patientUserId3 = insertTestUser(jdbcTemplate, "DNI7654323", FIRST, LAST, "patient3@example.com", "+54-11-5555-3333");
        UUID patientId3 = insertTestPatient(jdbcTemplate, patientUserId3, "AFF999999", "OtherCare", "Standard");
        
        insertTestAppointment(jdbcTemplate, medicId, patientId1, LocalDateTime.now().plusDays(1), "Patient 1 appointment");
        insertTestAppointment(jdbcTemplate, medicId, patientId2, LocalDateTime.now().plusDays(2), "Patient 2 appointment");
        insertTestAppointment(jdbcTemplate, medicId, patientId3, LocalDateTime.now().plusDays(3), "Patient 3 appointment");

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> affiliate1Result = appointmentJdbcDao.findPatientsByMedic(medicId, "AFF123456", null, null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(affiliate1Result);
        assertEquals(1, affiliate1Result.getItems().size());
        assertEquals("AFF123456", affiliate1Result.getItems().get(0).getAffiliateNumber());
        assertEquals(patientId1, affiliate1Result.getItems().get(0).getId());
        
    }

    @Rollback
    @Test
    public void testFindPatientsByMedicIdNumber(){
        // 1. Precondiciones
        UUID medicUserId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, medicUserId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser(jdbcTemplate, "DNI1111111", FIRST, LAST, "patient1@example.com", "+54-11-5555-1111");
        UUID patientId1 = insertTestPatient(jdbcTemplate, patientUserId1, "AFF123456", "HealthPlus", "Premium");
        
        UUID patientUserId2 = insertTestUser(jdbcTemplate, "DNI2222222", FIRST, LAST, "patient2@example.com", "+54-11-5555-2222");
        UUID patientId2 = insertTestPatient(jdbcTemplate, patientUserId2, "AFF654321", "MediCare", "Basic");
        
        UUID patientUserId3 = insertTestUser(jdbcTemplate, "DNI3333333", FIRST, LAST, "patient3@example.com", "+54-11-5555-3333");
        UUID patientId3 = insertTestPatient(jdbcTemplate, patientUserId3, "AFF999999", "OtherCare", "Standard");
        
        insertTestAppointment(jdbcTemplate, medicId, patientId1, LocalDateTime.now().plusDays(1), "Patient 1 appointment");
        insertTestAppointment(jdbcTemplate, medicId, patientId2, LocalDateTime.now().plusDays(2), "Patient 2 appointment");
        insertTestAppointment(jdbcTemplate, medicId, patientId3, LocalDateTime.now().plusDays(3), "Patient 3 appointment");

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> idNumber1Result = appointmentJdbcDao.findPatientsByMedic(medicId, null, "DNI1111111", null, null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(idNumber1Result);
        assertEquals(1, idNumber1Result.getItems().size());
        assertEquals("DNI1111111", idNumber1Result.getItems().get(0).getUser().getIdNumber());
        assertEquals(patientId1, idNumber1Result.getItems().get(0).getId());
        
    }

    @Rollback
    @Test
    public void testFindPatientsByMedicCoverageName(){
        // 1. Precondiciones
        UUID medicUserId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, medicUserId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient1@example.com", "+54-11-5555-1111");
        UUID patientId1 = insertTestPatient(jdbcTemplate, patientUserId1, "AFF123456", "HealthPlus", "Premium");
        
        UUID patientUserId2 = insertTestUser(jdbcTemplate, "DNI7654322", FIRST, LAST, "patient2@example.com", "+54-11-5555-2222");
        UUID patientId2 = insertTestPatient(jdbcTemplate, patientUserId2, "AFF654321", "MediCare", "Basic");
        
        UUID patientUserId3 = insertTestUser(jdbcTemplate, "DNI7654323", FIRST, LAST, "patient3@example.com", "+54-11-5555-3333");
        UUID patientId3 = insertTestPatient(jdbcTemplate, patientUserId3, "AFF999999", "OtherCare", "Standard");
        
        UUID patientUserId4 = insertTestUser(jdbcTemplate, "DNI7654324", FIRST, LAST, "patient4@example.com", "+54-11-5555-4444");
        UUID patientId4 = insertTestPatient(jdbcTemplate, patientUserId4, "AFF111111", "Osde", "Gold");
        
        insertTestAppointment(jdbcTemplate, medicId, patientId1, LocalDateTime.now().plusDays(1), "Patient 1 appointment");
        insertTestAppointment(jdbcTemplate, medicId, patientId2, LocalDateTime.now().plusDays(2), "Patient 2 appointment");
        insertTestAppointment(jdbcTemplate, medicId, patientId3, LocalDateTime.now().plusDays(3), "Patient 3 appointment");
        insertTestAppointment(jdbcTemplate, medicId, patientId4, LocalDateTime.now().plusDays(4), "Patient 4 appointment");

        // 2. Ejercitar la class under test
        PaginatedResult<Patient> healthPlusResult = appointmentJdbcDao.findPatientsByMedic(medicId, null, null, "HealthPlus", null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(healthPlusResult);
        assertEquals(1, healthPlusResult.getItems().size());
        assertEquals("HealthPlus", healthPlusResult.getItems().get(0).getCoverageName());
        assertEquals(patientId1, healthPlusResult.getItems().get(0).getId());
    }

    @Rollback
    @Test
    public void testFindAppointmentsWithMultipleFilters(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime targetDate = LocalDateTime.of(2025, 10, 15, 10, 0);
        LocalDateTime beforeRange = LocalDateTime.of(2025, 10, 14, 10, 0);
        LocalDateTime afterRange = LocalDateTime.of(2025, 10, 16, 10, 0);
        
        UUID appointmentInRange = insertTestAppointment(jdbcTemplate, medicId, patientId, targetDate, "In range");
        insertTestAppointment(jdbcTemplate, medicId, patientId, beforeRange, "Before range");
        insertTestAppointment(jdbcTemplate, medicId, patientId, afterRange, "After range");
        
        UUID otherMedicUserId = insertTestUser(jdbcTemplate, "DNI9999999", FIRST, LAST, "other@example.com", "+54-11-5555-9999");
        UUID otherMedicId = insertTestMedic(jdbcTemplate, otherMedicUserId, "MED999999", "Dermatology");
        insertTestAppointment(jdbcTemplate, otherMedicId, patientId, targetDate, "Different medic");
        LocalDateTime startDate = LocalDateTime.of(2025, 10, 15, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2025, 10, 15, 23, 59);

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> result = appointmentJdbcDao.findAll(medicId, patientId, startDate, endDate, false, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        Appointment appointment = result.getItems().get(0);
        assertEquals(medicId, appointment.getMedic().getId());
        assertEquals(patientId, appointment.getPatient().getId());
        assertEquals(targetDate, appointment.getAppointmentAt());
        assertEquals("In range", appointment.getReason());
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        for (int i = 1; i <= 5; i++) {
            insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(i), "Appointment " + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> page1 = appointmentJdbcDao.findAll(medicId, null, null, null, false, 1, 2);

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
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        for (int i = 1; i <= 5; i++) {
            insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(i), "Appointment " + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> page2 = appointmentJdbcDao.findAll(medicId, null, null, null, false, 2, 2);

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
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        for (int i = 1; i <= 5; i++) {
            insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(i), "Appointment " + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> page3 = appointmentJdbcDao.findAll(medicId, null, null, null, false, 3, 2);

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
        UUID medicUserId1 = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(jdbcTemplate, medicUserId1, LICENSE_NUMBER, SPECIALTY);
        
        UUID medicUserId2 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "medic2@example.com", "+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(jdbcTemplate, medicUserId2, "MED654321", "Dermatology");
        
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI9876543", FIRST, LAST, "patient@example.com", "+54-11-5555-3333");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        for (int i = 1; i <= 7; i++) {
            insertTestAppointment(jdbcTemplate, medicId1, patientId, LocalDateTime.now().plusDays(i), "Medic1 Appointment " + i);
        }
        
        for (int i = 1; i <= 3; i++) {
            insertTestAppointment(jdbcTemplate, medicId2, patientId, LocalDateTime.now().plusDays(i + 10), "Medic2 Appointment " + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> page1 = appointmentJdbcDao.findAll(medicId1, null, null, null, false, 1, 3);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(3, page1.getItems().size());
        assertEquals(7, page1.getTotalItems());
        assertEquals(3, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
        assertTrue(page1.getItems().stream().allMatch(a -> a.getMedic().getId().equals(medicId1)));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage2(){
        // 1. Precondiciones
        UUID medicUserId1 = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(jdbcTemplate, medicUserId1, LICENSE_NUMBER, SPECIALTY);
        
        UUID medicUserId2 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "medic2@example.com", "+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(jdbcTemplate, medicUserId2, "MED654321", "Dermatology");
        
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI9876543", FIRST, LAST, "patient@example.com", "+54-11-5555-3333");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        for (int i = 1; i <= 7; i++) {
            insertTestAppointment(jdbcTemplate, medicId1, patientId, LocalDateTime.now().plusDays(i), "Medic1 Appointment " + i);
        }
        
        for (int i = 1; i <= 3; i++) {
            insertTestAppointment(jdbcTemplate, medicId2, patientId, LocalDateTime.now().plusDays(i + 10), "Medic2 Appointment " + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> page2 = appointmentJdbcDao.findAll(medicId1, null, null, null, false, 2, 3);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(3, page2.getItems().size());
        assertEquals(7, page2.getTotalItems());
        assertEquals(3, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
        assertTrue(page2.getItems().stream().allMatch(a -> a.getMedic().getId().equals(medicId1)));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage3LastPage(){
        // 1. Precondiciones
        UUID medicUserId1 = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(jdbcTemplate, medicUserId1, LICENSE_NUMBER, SPECIALTY);
        
        UUID medicUserId2 = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST,  "medic2@example.com", "+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(jdbcTemplate, medicUserId2, "MED654321", "Dermatology");
        
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI9876543", FIRST, LAST,  "patient@example.com", "+54-11-5555-3333");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        for (int i = 1; i <= 7; i++) {
            insertTestAppointment(jdbcTemplate, medicId1, patientId, LocalDateTime.now().plusDays(i), "Medic1 Appointment " + i);
        }
        
        for (int i = 1; i <= 3; i++) {
            insertTestAppointment(jdbcTemplate, medicId2, patientId, LocalDateTime.now().plusDays(i + 10), "Medic2 Appointment " + i);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> page3 = appointmentJdbcDao.findAll(medicId1, null, null, null, false, 3, 3);

        // 3. Postcondiciones
        assertNotNull(page3);
        assertEquals(1, page3.getItems().size());
        assertEquals(7, page3.getTotalItems());
        assertEquals(3, page3.getTotalPages());
        assertEquals(3, page3.getCurrentPage());
        assertTrue(page3.getItems().stream().allMatch(a -> a.getMedic().getId().equals(medicId1)));
    }

    @Rollback
    @Test
    public void testOrderingAscending(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime firstDate = LocalDateTime.of(2025, 10, 15, 10, 0);
        LocalDateTime secondDate = LocalDateTime.of(2025, 10, 16, 10, 0);
        LocalDateTime thirdDate = LocalDateTime.of(2025, 10, 17, 10, 0);
        
        UUID firstAppointment = insertTestAppointment(jdbcTemplate, medicId, patientId, firstDate, "First");
        UUID secondAppointment = insertTestAppointment(jdbcTemplate, medicId, patientId, secondDate, "Second");
        UUID thirdAppointment = insertTestAppointment(jdbcTemplate, medicId, patientId, thirdDate, "Third");

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> ascendingResult = appointmentJdbcDao.findAll(medicId, null, null, null, false, 1, 10);

        // 3. Postcondiciones
        assertNotNull(ascendingResult);
        assertEquals(3, ascendingResult.getItems().size());
        List<Appointment> ascendingAppointments = ascendingResult.getItems();
        assertTrue("First appointment should be earliest", 
                ascendingAppointments.get(0).getAppointmentAt().isBefore(ascendingAppointments.get(1).getAppointmentAt()));
        assertTrue("Second appointment should be before third", 
                ascendingAppointments.get(1).getAppointmentAt().isBefore(ascendingAppointments.get(2).getAppointmentAt()));
        
        assertEquals(firstDate, ascendingAppointments.get(0).getAppointmentAt());
        assertEquals(secondDate, ascendingAppointments.get(1).getAppointmentAt());
        assertEquals(thirdDate, ascendingAppointments.get(2).getAppointmentAt());
    }

    @Rollback
    @Test
    public void testOrderingDescending(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, "DNI7654321", FIRST, LAST, "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, "AFF765432", "INS123456", "Plan A");

        LocalDateTime firstDate = LocalDateTime.of(2025, 10, 15, 10, 0);
        LocalDateTime secondDate = LocalDateTime.of(2025, 10, 16, 10, 0);
        LocalDateTime thirdDate = LocalDateTime.of(2025, 10, 17, 10, 0);
        
        UUID firstAppointment = insertTestAppointment(jdbcTemplate, medicId, patientId, firstDate, "First");
        UUID secondAppointment = insertTestAppointment(jdbcTemplate, medicId, patientId, secondDate, "Second");
        UUID thirdAppointment = insertTestAppointment(jdbcTemplate, medicId, patientId, thirdDate, "Third");

        // 2. Ejercitar la class under test
        PaginatedResult<Appointment> descendingResult = appointmentJdbcDao.findAll(medicId, null, null, null, true, 1, 10);

        // 3. Postcondiciones
        assertNotNull(descendingResult);
        assertEquals(3, descendingResult.getItems().size());
        List<Appointment> descendingAppointments = descendingResult.getItems();
        assertTrue("First appointment should be latest in descending", 
                descendingAppointments.get(0).getAppointmentAt().isAfter(descendingAppointments.get(1).getAppointmentAt()));
        assertTrue("Second appointment should be after third in descending", 
                descendingAppointments.get(1).getAppointmentAt().isAfter(descendingAppointments.get(2).getAppointmentAt()));
        
        assertEquals(thirdDate, descendingAppointments.get(0).getAppointmentAt());
        assertEquals(secondDate, descendingAppointments.get(1).getAppointmentAt());
        assertEquals(firstDate, descendingAppointments.get(2).getAppointmentAt());
    }


}
