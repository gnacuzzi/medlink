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

    private UUID insertTestUser(String idNumber, String email, String mobile) {
        UUID userId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO users (id, id_number, first_name, last_name, date_of_birth, email, mobile, password_hash) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                userId, idNumber, FIRST, LAST, DOB, email, mobile, PWD_HASH);
        return userId;
    }

    private UUID insertTestMedic(UUID userId, String licenceNumber, String specialty) {
        UUID medicId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO medics (id, user_id, license_number, specialty) VALUES (?, ?, ?, ?)",
                medicId, userId, licenceNumber, specialty);
        return medicId;
    }

    private UUID insertTestPatient(UUID userId, String affiliateNumber, String coverageName, String coveragePlan) {
        UUID patientId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO patients (id, user_id, affiliate_number, coverage_name, coverage_plan) VALUES (?, ?, ?, ?, ?)",
                patientId, userId, affiliateNumber, coverageName, coveragePlan);
        return patientId;
    }

    private UUID insertTestAppointment(UUID medicId, UUID patientId, LocalDateTime appointmentAt, String reason) {
        UUID appointmentId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO appointments (id, medic_id, patient_id, appointment_at, reason) VALUES (?, ?, ?, ?, ?)",
                appointmentId, medicId, patientId, Timestamp.valueOf(appointmentAt), reason);
        return appointmentId;
    }

    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones - Insert user, medic and patient data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);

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
        // 1. Precondiciones - Insert appointment data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        UUID appointmentId = insertTestAppointment(medicId, patientId, appointmentAt, REASON);

        // 2. Ejercitar la class under test
        appointmentJdbcDao.delete(appointmentId);

        // 3. Postcondiciones - Appointment should not be found
        try {
            Appointment deletedAppointment = appointmentJdbcDao.findById(appointmentId);
            fail("Expected appointment to be deleted");
        } catch (Exception e) {
            // Expected - appointment should not exist
        }
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones - Insert appointment data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        UUID appointmentId = insertTestAppointment(medicId, patientId, appointmentAt, REASON);
        
        // Get the appointment and modify it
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
        // 1. Precondiciones - Insert appointment data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        insertTestAppointment(medicId, patientId, appointmentAt, REASON);

        // 2. Ejercitar la class under test
        boolean hasConflict = appointmentJdbcDao.hasConflictingAppointment(medicId, appointmentAt, null);

        //3. Postcondiciones
        assertFalse(hasConflict);
    }

    @Rollback
    @Test
    public void testHasConflictingAppointmentExcludingItself(){
        // 1. Precondiciones - Insert appointment data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        UUID appointmentId = insertTestAppointment(medicId, patientId, appointmentAt, REASON);

        // 2. Ejercitar la class under test - mismo horario pero excluyendo el appointment actual
        boolean hasConflictExcludingItself = appointmentJdbcDao.hasConflictingAppointment(medicId, appointmentAt, appointmentId);

        //3. Postcondiciones
        assertFalse(hasConflictExcludingItself);
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones - Insert appointment data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        UUID appointmentId = insertTestAppointment(medicId, patientId, appointmentAt, REASON);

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
        // 1. Precondiciones - Insert multiple appointments for a medic
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId1 = insertTestUser("DNI7654321", "patient1@example.com","+54-11-5555-1111");
        UUID patientId1 = insertTestPatient(patientUserId1, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        UUID patientUserId2 = insertTestUser("DNI7654322", "patient2@example.com", "+54-11-5555-3111");
        UUID patientId2 = insertTestPatient(patientUserId2, "AFF654321", "MediCare", "Basic");
        
        LocalDateTime appointmentAt1 = LocalDateTime.now().plusDays(1);
        LocalDateTime appointmentAt2 = LocalDateTime.now().plusDays(2);
        insertTestAppointment(medicId, patientId1, appointmentAt1, REASON);
        insertTestAppointment(medicId, patientId2, appointmentAt2, REASON);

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
        // 1. Precondiciones - Insert multiple appointments for a patient
        UUID userId1 = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(userId1, LICENSE_NUMBER, SPECIALTY);
        UUID userId2 = insertTestUser("DNI7654321", "medic2@example.com","+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(userId2, "MED654321", "Dermatology");
        UUID patientUserId = insertTestUser("DNI7654322", "patient@example.com","+54-11-5555-1311");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime appointmentAt1 = LocalDateTime.now().plusDays(1);
        LocalDateTime appointmentAt2 = LocalDateTime.now().plusDays(2);
        insertTestAppointment(medicId1, patientId, appointmentAt1, REASON);
        insertTestAppointment(medicId2, patientId, appointmentAt2, REASON);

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
        // 1. Precondiciones - Insert appointments for specific medic and patient
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        insertTestAppointment(medicId, patientId, appointmentAt, REASON);
        
        UUID otherPatientUserId = insertTestUser("DNI7654322", "other@example.com", "+54-11-5585-1111");
        UUID otherPatientId = insertTestPatient(otherPatientUserId, "AFF999999", "OtherCare", "Standard");
        insertTestAppointment(medicId, otherPatientId, LocalDateTime.now().plusDays(2), REASON);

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
        // 1. Precondiciones - Insert appointments at different dates
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime targetDate = LocalDateTime.of(2025, 10, 15, 10, 0);
        LocalDateTime beforeDate = LocalDateTime.of(2025, 10, 14, 10, 0);
        LocalDateTime afterDate = LocalDateTime.of(2025, 10, 16, 10, 0);
        
        insertTestAppointment(medicId, patientId, beforeDate, "Before");
        insertTestAppointment(medicId, patientId, targetDate, "Target");
        insertTestAppointment(medicId, patientId, afterDate, "After");

        // 2. Ejercitar la class under test - buscar desde target date
        LocalDateTime startDate = LocalDateTime.of(2025, 10, 15, 0, 0);
        PaginatedResult<Appointment> result = appointmentJdbcDao.findAll(medicId, null, startDate, null, true, 1, 10);

        // 3. Postcondiciones - debe incluir target y after, pero no before
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.getItems().stream().allMatch(a -> a.getAppointmentAt().isAfter(startDate) || a.getAppointmentAt().isEqual(startDate)));
    }

    @Rollback
    @Test
    public void testFindByEndDate(){
        // 1. Precondiciones - Insert appointments at different dates
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime targetDate = LocalDateTime.of(2025, 10, 15, 10, 0);
        LocalDateTime beforeDate = LocalDateTime.of(2025, 10, 14, 10, 0);
        LocalDateTime afterDate = LocalDateTime.of(2025, 10, 16, 10, 0);
        
        insertTestAppointment(medicId, patientId, beforeDate, "Before");
        insertTestAppointment(medicId, patientId, targetDate, "Target");
        insertTestAppointment(medicId, patientId, afterDate, "After");

        // 2. Ejercitar la class under test - buscar hasta target date
        LocalDateTime endDate = LocalDateTime.of(2025, 10, 15, 23, 59);
        PaginatedResult<Appointment> result = appointmentJdbcDao.findAll(medicId, null, null, endDate, true, 1, 10);

        // 3. Postcondiciones - debe incluir before y target, pero no after
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
        assertTrue(result.getItems().stream().allMatch(a -> a.getAppointmentAt().isBefore(endDate) || a.getAppointmentAt().isEqual(endDate)));
    }

    @Rollback
    @Test
    public void testFindAll(){
        // 1. Precondiciones - Insert multiple appointments
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime appointmentAt1 = LocalDateTime.now().plusDays(1);
        LocalDateTime appointmentAt2 = LocalDateTime.now().plusDays(2);
        insertTestAppointment(medicId, patientId, appointmentAt1, REASON);
        insertTestAppointment(medicId, patientId, appointmentAt2, REASON);

        // 2. Ejercitar la class under test - buscar sin filtros
        PaginatedResult<Appointment> result = appointmentJdbcDao.findAll(null, null, null, null, true, 1, 10);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(2, result.getItems().size());
    }

    @Rollback
    @Test
    public void testHasNoConflictingAppointment(){
        // 1. Precondiciones - Insert appointment at specific time
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        LocalDateTime appointmentAt = LocalDateTime.now().plusDays(1);
        insertTestAppointment(medicId, patientId, appointmentAt, REASON);

        // 2. Ejercitar la class under test - buscar conflicto en hora diferente
        LocalDateTime differentTime = appointmentAt.plusHours(2);
        boolean hasConflict = appointmentJdbcDao.hasConflictingAppointment(medicId, differentTime, null);

        //3. Postcondiciones
        assertFalse(hasConflict);
    }


    @Rollback
    @Test
    public void testFindMedicsByPatientPatientId(){
        // 1. Precondiciones - Insert appointments between patient and multiple medics
        UUID medicUserId1 = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(medicUserId1, LICENSE_NUMBER, SPECIALTY);
        
        UUID medicUserId2 = insertTestUser("DNI7654321", "medic2@example.com", "+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(medicUserId2, "MED654321", "Dermatology");
        
        UUID patientUserId = insertTestUser("DNI9876543", "patient@example.com", "+54-11-5555-3333");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        insertTestAppointment(medicId1, patientId, LocalDateTime.now().plusDays(1), "Cardiology appointment");
        insertTestAppointment(medicId2, patientId, LocalDateTime.now().plusDays(2), "Dermatology appointment");
        
        UUID otherPatientUserId = insertTestUser("DNI1111111", "other@example.com", "+54-11-5555-4444");
        UUID otherPatientId = insertTestPatient(otherPatientUserId, "AFF999999", "OtherCare", "Basic");
        insertTestAppointment(medicId1, otherPatientId, LocalDateTime.now().plusDays(3), "Other patient appointment");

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
        // 1. Precondiciones - Insert appointments with medics of different specialties
        UUID medicUserId1 = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(medicUserId1, LICENSE_NUMBER, "Cardiology");
        
        UUID medicUserId2 = insertTestUser("DNI7654321", "medic2@example.com", "+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(medicUserId2, "MED654321", "Dermatology");
        
        UUID medicUserId3 = insertTestUser("DNI7654322", "medic3@example.com", "+54-11-5555-2222");
        UUID medicId3 = insertTestMedic(medicUserId3, "MED654322", "Neurology");
        
        UUID patientUserId = insertTestUser("DNI9876543", "patient@example.com", "+54-11-5555-3333");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        insertTestAppointment(medicId1, patientId, LocalDateTime.now().plusDays(1), "Cardiology appointment");
        insertTestAppointment(medicId2, patientId, LocalDateTime.now().plusDays(2), "Dermatology appointment");
        insertTestAppointment(medicId3, patientId, LocalDateTime.now().plusDays(3), "Neurology appointment");

        // 2. Ejercitar la class under test - filter by specialty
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
        // 1. Precondiciones - Insert appointments with medics with different license numbers
        UUID medicUserId1 = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId1 = insertTestMedic(medicUserId1, "MED123456", SPECIALTY);
        
        UUID medicUserId2 = insertTestUser("DNI7654321", "medic2@example.com", "+54-11-5555-1111");
        UUID medicId2 = insertTestMedic(medicUserId2, "MED654321", "Dermatology");
        
        UUID medicUserId3 = insertTestUser("DNI7654322", "medic3@example.com", "+54-11-5555-2222");
        UUID medicId3 = insertTestMedic(medicUserId3, "MED999999", "Neurology");
        
        UUID patientUserId = insertTestUser("DNI9876543", "patient@example.com", "+54-11-5555-3333");
        UUID patientId = insertTestPatient(patientUserId, AFFILIATE_NUMBER, COVERAGE_NAME, COVERAGE_PLAN);
        
        insertTestAppointment(medicId1, patientId, LocalDateTime.now().plusDays(1), "First appointment");
        insertTestAppointment(medicId2, patientId, LocalDateTime.now().plusDays(2), "Second appointment");
        insertTestAppointment(medicId3, patientId, LocalDateTime.now().plusDays(3), "Third appointment");

        // 2. Ejercitar la class under test - filter by license number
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
        // 1. Precondiciones - Insert appointments between medic and multiple patients
        UUID medicUserId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(medicUserId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser("DNI7654321", "patient1@example.com", "+54-11-5555-1111");
        UUID patientId1 = insertTestPatient(patientUserId1, "AFF123456", "HealthPlus", "Premium");
        
        UUID patientUserId2 = insertTestUser("DNI7654322", "patient2@example.com", "+54-11-5555-2222");
        UUID patientId2 = insertTestPatient(patientUserId2, "AFF654321", "MediCare", "Basic");
        
        insertTestAppointment(medicId, patientId1, LocalDateTime.now().plusDays(1), "Patient 1 appointment");
        insertTestAppointment(medicId, patientId2, LocalDateTime.now().plusDays(2), "Patient 2 appointment");
        
        UUID otherMedicUserId = insertTestUser("DNI1111111", "othermedic@example.com", "+54-11-5555-4444");
        UUID otherMedicId = insertTestMedic(otherMedicUserId, "MED999999", "Dermatology");
        insertTestAppointment(otherMedicId, patientId1, LocalDateTime.now().plusDays(3), "Other medic appointment");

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
        // 1. Precondiciones - Insert appointments with patients with different affiliate numbers
        UUID medicUserId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(medicUserId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser("DNI7654321", "patient1@example.com", "+54-11-5555-1111");
        UUID patientId1 = insertTestPatient(patientUserId1, "AFF123456", "HealthPlus", "Premium");
        
        UUID patientUserId2 = insertTestUser("DNI7654322", "patient2@example.com", "+54-11-5555-2222");
        UUID patientId2 = insertTestPatient(patientUserId2, "AFF654321", "MediCare", "Basic");
        
        UUID patientUserId3 = insertTestUser("DNI7654323", "patient3@example.com", "+54-11-5555-3333");
        UUID patientId3 = insertTestPatient(patientUserId3, "AFF999999", "OtherCare", "Standard");
        
        insertTestAppointment(medicId, patientId1, LocalDateTime.now().plusDays(1), "Patient 1 appointment");
        insertTestAppointment(medicId, patientId2, LocalDateTime.now().plusDays(2), "Patient 2 appointment");
        insertTestAppointment(medicId, patientId3, LocalDateTime.now().plusDays(3), "Patient 3 appointment");

        // 2. Ejercitar la class under test - filter by affiliate number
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
        // 1. Precondiciones - Insert appointments with patients with different ID numbers
        UUID medicUserId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(medicUserId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser("DNI1111111", "patient1@example.com", "+54-11-5555-1111");
        UUID patientId1 = insertTestPatient(patientUserId1, "AFF123456", "HealthPlus", "Premium");
        
        UUID patientUserId2 = insertTestUser("DNI2222222", "patient2@example.com", "+54-11-5555-2222");
        UUID patientId2 = insertTestPatient(patientUserId2, "AFF654321", "MediCare", "Basic");
        
        UUID patientUserId3 = insertTestUser("DNI3333333", "patient3@example.com", "+54-11-5555-3333");
        UUID patientId3 = insertTestPatient(patientUserId3, "AFF999999", "OtherCare", "Standard");
        
        // Insert appointments
        insertTestAppointment(medicId, patientId1, LocalDateTime.now().plusDays(1), "Patient 1 appointment");
        insertTestAppointment(medicId, patientId2, LocalDateTime.now().plusDays(2), "Patient 2 appointment");
        insertTestAppointment(medicId, patientId3, LocalDateTime.now().plusDays(3), "Patient 3 appointment");

        // 2. Ejercitar la class under test - filter by ID number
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
        // 1. Precondiciones - Insert appointments with patients with different coverage names
        UUID medicUserId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(medicUserId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser("DNI7654321", "patient1@example.com", "+54-11-5555-1111");
        UUID patientId1 = insertTestPatient(patientUserId1, "AFF123456", "HealthPlus", "Premium");
        
        UUID patientUserId2 = insertTestUser("DNI7654322", "patient2@example.com", "+54-11-5555-2222");
        UUID patientId2 = insertTestPatient(patientUserId2, "AFF654321", "MediCare", "Basic");
        
        UUID patientUserId3 = insertTestUser("DNI7654323", "patient3@example.com", "+54-11-5555-3333");
        UUID patientId3 = insertTestPatient(patientUserId3, "AFF999999", "OtherCare", "Standard");
        
        UUID patientUserId4 = insertTestUser("DNI7654324", "patient4@example.com", "+54-11-5555-4444");
        UUID patientId4 = insertTestPatient(patientUserId4, "AFF111111", "HealthPlusExtra", "Gold");
        
        insertTestAppointment(medicId, patientId1, LocalDateTime.now().plusDays(1), "Patient 1 appointment");
        insertTestAppointment(medicId, patientId2, LocalDateTime.now().plusDays(2), "Patient 2 appointment");
        insertTestAppointment(medicId, patientId3, LocalDateTime.now().plusDays(3), "Patient 3 appointment");
        insertTestAppointment(medicId, patientId4, LocalDateTime.now().plusDays(4), "Patient 4 appointment");

        // 2. Ejercitar la class under test - filter by coverage name
        PaginatedResult<Patient> healthPlusResult = appointmentJdbcDao.findPatientsByMedic(medicId, null, null, "HealthPlus", null, 1, 10);

        // 3. Postcondiciones
        assertNotNull(healthPlusResult);
        assertEquals(1, healthPlusResult.getItems().size());
        assertEquals("HealthPlus", healthPlusResult.getItems().get(0).getCoverageName());
        assertEquals(patientId1, healthPlusResult.getItems().get(0).getId());
    }


}
