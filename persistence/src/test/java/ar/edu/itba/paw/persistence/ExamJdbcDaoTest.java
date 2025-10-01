package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.Appointment;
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
import org.springframework.test.jdbc.JdbcTestUtils;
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
public class ExamJdbcDaoTest {

    private static final String ID_NUMBER = "DNI1234567";
    private static final String FIRST = "Dr. John";
    private static final String LAST = "Doe";
    private static final LocalDate DOB = LocalDate.of(1980, 1, 1);
    private static final String EMAIL = "john.doe@example.com";
    private static final String MOBILE = "+54-11-5555-0000";
    private static final String PWD_HASH = "$2a$10$hashDeEjemplo";
    private static final String AFFILIATE_NUMBER = "AFF123456";
    private static final String COVERAGE_NAME = "HealthPlus";
    private static final String COVERAGE_PLAN = "Premium";
    private static final String LICENSE_NUMBER = "MED123456";
    private static final String SPECIALTY = "Cardiology";
    private static final String EXAM_DESCRIPTION = "Blood test for cholesterol levels";
    private static final String EXAM_TYPE = "Blood Test";
    private static final String RESULT_RESPONSE = "Normal values";
    private static final String APPOINTMENT_REASON = "Regular checkup";

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ExamJdbcDao examDao;

    @Autowired
    private DataSource ds;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    private UUID insertTestUser(String idNumber, String email, String mobile) {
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
            ps.setString(2, idNumber);
            ps.setString(3, FIRST);
            ps.setString(4, LAST);
            ps.setDate(5, dobSql);
            ps.setString(6, email);
            ps.setString(7, mobile);
            ps.setString(8, PWD_HASH);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            return ps;
        });

        return UUID.fromString(userId);
    }

    private UUID insertTestMedic(UUID userId, String licenseNumber) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        String medicId = UUID.randomUUID().toString();

        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO medics (" +
                            " id, user_id, license_number, specialty, appointment_duration, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, medicId);
            ps.setString(2, userId.toString());
            ps.setString(3, licenseNumber);
            ps.setString(4, SPECIALTY);
            ps.setTime(5, java.sql.Time.valueOf(LocalTime.of(0, 30))); // 30 min duration
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });

        return UUID.fromString(medicId);
    }

    private UUID insertTestPatient(UUID userId, String affiliateNumber) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        String patientId = UUID.randomUUID().toString();
        
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO patients (" +
                            " id, user_id, affiliate_number, coverage_name, coverage_plan, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, patientId);
            ps.setString(2, userId.toString());
            ps.setString(3, affiliateNumber);
            ps.setString(4, COVERAGE_NAME);
            ps.setString(5, COVERAGE_PLAN);
            ps.setTimestamp(6, now);
            ps.setTimestamp(7, now);
            return ps;
        });
        
        return UUID.fromString(patientId);
    }

    private UUID insertTestAppointment(UUID medicId, UUID patientId, LocalDateTime appointmentAt) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        String appointmentId = UUID.randomUUID().toString();
        
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO appointments (" +
                            " id, medic_id, patient_id, appointment_at, reason, duration, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, appointmentId);
            ps.setString(2, medicId.toString());
            ps.setString(3, patientId.toString());
            ps.setTimestamp(4, Timestamp.valueOf(appointmentAt));
            ps.setString(5, APPOINTMENT_REASON);
            ps.setTime(6, java.sql.Time.valueOf(LocalTime.of(0, 30))); // 30 min duration
            ps.setTimestamp(7, now);
            ps.setTimestamp(8, now);
            return ps;
        });
        
        return UUID.fromString(appointmentId);
    }

    private UUID insertTestFolder() {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        String folderId = UUID.randomUUID().toString();
        
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO folders (" +
                            " id, created_at, updated_at" +
                            ") VALUES (?, ?, ?)"
            );
            ps.setString(1, folderId);
            ps.setTimestamp(2, now);
            ps.setTimestamp(3, now);
            return ps;
        });
        
        return UUID.fromString(folderId);
    }

    private UUID insertTestExam(UUID appointmentId, UUID patientId, UUID medicId, String description, String type, UUID orderFolderId, UUID resultFolderId) {
        final Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        String examId = UUID.randomUUID().toString();
        
        jdbcTemplate.update(con -> {
            final PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO exams (" +
                            " id, appointment_id, patient_id, medic_id, description, type, order_folder_id, result_folder_id, created_at, updated_at" +
                            ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
            ps.setString(1, examId);
            ps.setString(2, appointmentId != null ? appointmentId.toString() : null);
            ps.setString(3, patientId.toString());
            ps.setString(4, medicId.toString());
            ps.setString(5, description);
            ps.setString(6, type);
            ps.setString(7, orderFolderId != null ? orderFolderId.toString() : null);
            ps.setString(8, resultFolderId != null ? resultFolderId.toString() : null);
            ps.setTimestamp(9, now);
            ps.setTimestamp(10, now);
            return ps;
        });
        
        return UUID.fromString(examId);
    }

    @Rollback
    @Test
    public void testCreate() {
        // 1. Precondiciones - Insert all required data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, "AFF765432");
        UUID appointmentId = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder();
        UUID resultFolderId = insertTestFolder();
        
        // Create Exam object
        Exam exam = new Exam();
        exam.setDescription(EXAM_DESCRIPTION);
        exam.setType(EXAM_TYPE);
        
        // Set related entities (usando objetos mock para el test)
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        exam.setAppointment(appointment);
        
        Patient patient = new Patient();
        patient.setId(patientId);
        exam.setPatient(patient);
        
        Medic medic = new Medic();
        medic.setId(medicId);
        exam.setMedic(medic);

        // 2. Ejercitar la class under test
        Exam createdExam = examDao.create(exam, orderFolderId, resultFolderId);

        //3. Postcondiciones
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "exams"));
        assertNotNull(createdExam);
        assertNotNull(createdExam.getId());
        assertEquals(EXAM_DESCRIPTION, createdExam.getDescription());
        assertEquals(EXAM_TYPE, createdExam.getType());
        assertEquals(patientId, createdExam.getPatient().getId());
        assertEquals(medicId, createdExam.getMedic().getId());
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones - Insert exam data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, "AFF765432");
        UUID appointmentId = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder();
        UUID resultFolderId = insertTestFolder();
        UUID examId = insertTestExam(appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);
        
        // Create updated exam object
        Exam updatedExam = new Exam();
        updatedExam.setDescription("Updated description");
        updatedExam.setType("Updated Type");
        updatedExam.setResultResponse(RESULT_RESPONSE);

        // 2. Ejercitar la class under test
        Exam result = examDao.update(examId, updatedExam);

        //3. Postcondiciones
        assertNotNull(result);
        assertEquals(examId, result.getId());
        assertEquals("Updated description", result.getDescription());
        assertEquals("Updated Type", result.getType());
        assertEquals(RESULT_RESPONSE, result.getResultResponse());
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones - Insert exam data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, "AFF765432");
        UUID appointmentId = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder();
        UUID resultFolderId = insertTestFolder();
        UUID examId = insertTestExam(appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);

        // 2. Ejercitar la class under test
        examDao.delete(examId);

        //3. Postcondiciones - Exam should not be found
        Exam deletedExam = examDao.findById(examId);
        assertNull(deletedExam);
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "exams"));
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones - Insert exam data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, "AFF765432");
        UUID appointmentId = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder();
        UUID resultFolderId = insertTestFolder();
        UUID examId = insertTestExam(appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);

        // 2. Ejercitar la class under test
        Exam foundExam = examDao.findById(examId);

        //3. Postcondiciones
        assertNotNull(foundExam);
        assertEquals(examId, foundExam.getId());
        assertEquals(EXAM_DESCRIPTION, foundExam.getDescription());
        assertEquals(EXAM_TYPE, foundExam.getType());
        assertEquals(patientId, foundExam.getPatient().getId());
        assertEquals(medicId, foundExam.getMedic().getId());
    }

    @Rollback
    @Test
    public void testFindByInvalidId(){
        // 1. Precondiciones - Use a random UUID that doesn't exist
        UUID invalidId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        Exam foundExam = examDao.findById(invalidId);

        //3. Postcondiciones
        assertNull(foundExam);
    }

    /*
    todo: agregar la parte de buscar por appointment una vez que lo implementemos
    * */

    @Rollback
    @Test
    public void testFindByPatientId(){
        // 1. Precondiciones - Insert multiple exams for same patient
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, "AFF765432");
        UUID appointmentId1 = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID appointmentId2 = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(2));
        UUID orderFolderId = insertTestFolder();
        UUID resultFolderId = insertTestFolder();
        
        insertTestExam(appointmentId1, patientId, medicId, "Blood test", "Blood Test", orderFolderId, resultFolderId);
        insertTestExam(appointmentId2, patientId, medicId, "X-Ray", "Radiology", orderFolderId, resultFolderId);
        
        // Insert exam for different patient to verify filtering
        UUID otherPatientUserId = insertTestUser("DNI9876543", "otherpatient@example.com", "+54-11-5555-2222");
        UUID otherPatientId = insertTestPatient(otherPatientUserId, "AFF987654");
        UUID otherAppointmentId = insertTestAppointment(medicId, otherPatientId, LocalDateTime.now().plusDays(3));
        insertTestExam(otherAppointmentId, otherPatientId, medicId, "Other exam", "Other Type", orderFolderId, resultFolderId);

        // 2. Ejercitar la class under test
        List<Exam> exams = examDao.findAll(null, patientId, null);

        //3. Postcondiciones
        assertNotNull(exams);
        assertEquals(2, exams.size());
        assertTrue(exams.stream().allMatch(e -> e.getPatient().getId().equals(patientId)));
    }

    @Rollback
    @Test
    public void testFindByInvalidPatientId(){
        // 1. Precondiciones - Insert some exams but search with invalid patient ID
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, "AFF765432");
        UUID appointmentId = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder();
        UUID resultFolderId = insertTestFolder();
        
        insertTestExam(appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);
        
        UUID invalidPatientId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        List<Exam> exams = examDao.findAll(null, invalidPatientId, null);

        //3. Postcondiciones
        assertNotNull(exams);
        assertEquals(0, exams.size());
    }

    @Rollback
    @Test
    public void testFindByType(){
        // 1. Precondiciones - Insert multiple exams with same type
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, "AFF765432");
        UUID appointmentId1 = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID appointmentId2 = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(2));
        UUID orderFolderId = insertTestFolder();
        UUID resultFolderId = insertTestFolder();
        
        String specificType = "Blood Test";
        insertTestExam(appointmentId1, patientId, medicId, "Blood test 1", specificType, orderFolderId, resultFolderId);
        insertTestExam(appointmentId2, patientId, medicId, "Blood test 2", specificType, orderFolderId, resultFolderId);
        
        // Insert exam with different type to verify filtering
        UUID appointmentId3 = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(3));
        insertTestExam(appointmentId3, patientId, medicId, "X-Ray", "Radiology", orderFolderId, resultFolderId);

        // 2. Ejercitar la class under test
        List<Exam> exams = examDao.findAll(null, null, specificType);

        //3. Postcondiciones
        assertNotNull(exams);
        assertEquals(2, exams.size());
        assertTrue(exams.stream().allMatch(e -> e.getType().equals(specificType)));
    }

    @Rollback
    @Test
    public void testFindByInvalidType(){
        // 1. Precondiciones - Insert some exams but search with invalid type
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, "AFF765432");
        UUID appointmentId = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder();
        UUID resultFolderId = insertTestFolder();
        
        insertTestExam(appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);
        
        String invalidType = "NonExistentType";

        // 2. Ejercitar la class under test
        List<Exam> exams = examDao.findAll(null, null, invalidType);

        //3. Postcondiciones
        assertNotNull(exams);
        assertEquals(0, exams.size());
    }


    @Rollback
    @Test
    public void testGetResultsFolderId(){
        // 1. Precondiciones - Insert exam data directly
        UUID userId = insertTestUser(ID_NUMBER, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(userId, LICENSE_NUMBER);
        UUID patientUserId = insertTestUser("DNI7654321", "patient@example.com", "+54-11-5555-1111");
        UUID patientId = insertTestPatient(patientUserId, "AFF765432");
        UUID appointmentId = insertTestAppointment(medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder();
        UUID resultFolderId = insertTestFolder();
        UUID examId = insertTestExam(appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);

        // 2. Ejercitar la class under test
        UUID retrievedResultFolderId = examDao.getResultsFolderId(examId);

        //3. Postcondiciones
        assertNotNull(retrievedResultFolderId);
        assertEquals(resultFolderId, retrievedResultFolderId);
    }

}
