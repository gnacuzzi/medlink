package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.*;
import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class ExamJdbcDaoTest {

    private static final String ID_NUMBER = "DNI1234567";
    private static final String FIRST = "Dr. John";
    private static final String LAST = "Doe";
    private static final String EMAIL = "john.doe@example.com";
    private static final String MOBILE = "+54-11-5555-0000";
    private static final String LICENSE_NUMBER = "MED123456";
    private static final String SPECIALTY = "Cardiology";
    private static final String EXAM_DESCRIPTION = "Blood test for cholesterol levels";
    private static final String EXAM_TYPE = "Blood Test";
    private static final String RESULT_RESPONSE = "Normal values";
    
    private static final String PATIENT_ID_NUMBER = "DNI7654321";
    private static final String PATIENT_EMAIL = "patient@example.com";
    private static final String PATIENT_MOBILE = "+54-11-5555-1111";
    private static final String PATIENT_AFFILIATE = "AFF765432";
    private static final String PATIENT_INSURANCE = "INS123456";
    private static final String PATIENT_PLAN_A = "Plan A";
    private static final String PATIENT_PLAN_B = "Plan B";
    private static final String PATIENT_PLAN_C = "Plan C";
    
    private static final String OTHER_PATIENT_ID = "DNI9876543";
    private static final String OTHER_PATIENT_EMAIL = "otherpatient@example.com";
    private static final String OTHER_PATIENT_MOBILE = "+54-11-5555-2222";
    private static final String OTHER_PATIENT_AFFILIATE = "AFF987654";
    private static final String OTHER_PATIENT_INSURANCE = "INS654321";
    
    private static final String THIRD_PATIENT_ID = "DNI9999999";
    private static final String THIRD_PATIENT_EMAIL = "other@example.com";
    private static final String THIRD_PATIENT_MOBILE = "+54-11-5555-9999";
    private static final String THIRD_PATIENT_AFFILIATE = "AFF999999";
    private static final String THIRD_PATIENT_INSURANCE = "INS999999";
    
    private static final String PATIENT1_EMAIL = "patient1@example.com";
    private static final String PATIENT2_EMAIL = "patient2@example.com";
    
    private static final String UPDATED_DESCRIPTION = "Updated description";
    private static final String UPDATED_TYPE = "Updated Type";
    
    private static final String BLOOD_TEST_TYPE = "Blood Test";
    private static final String XRAY_TYPE = "Radiology";
    private static final String INVALID_TYPE = "NonExistentType";
    
    private static final String BLOOD_TEST_DESC = "Blood test";
    private static final String XRAY_DESC = "X-Ray";
    private static final String OTHER_EXAM_DESC = "Other exam";
    private static final String OTHER_TYPE = "Other Type";
    private static final String TARGET_EXAM_DESC = "Target exam";

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ExamJdbcDao examDao;

    @Autowired
    private DataSource ds;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }



    @Rollback
    @Test
    public void testCreate() {
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        Exam exam = new Exam();
        exam.setDescription(EXAM_DESCRIPTION);
        exam.setType(EXAM_TYPE);
        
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
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        UUID examId = insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);
        
        Exam updatedExam = new Exam();
        updatedExam.setDescription(UPDATED_DESCRIPTION);
        updatedExam.setType(UPDATED_TYPE);
        updatedExam.setResultResponse(RESULT_RESPONSE);

        // 2. Ejercitar la class under test
        Exam result = examDao.update(examId, updatedExam);

        //3. Postcondiciones
        assertNotNull(result);
        assertEquals(examId, result.getId());
        assertEquals(UPDATED_DESCRIPTION, result.getDescription());
        assertEquals(UPDATED_TYPE, result.getType());
        assertEquals(RESULT_RESPONSE, result.getResultResponse());
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        UUID examId = insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);

        // 2. Ejercitar la class under test
        examDao.delete(examId);

        //3. Postcondiciones
        Exam deletedExam = examDao.findById(examId);
        assertNull(deletedExam);
        assertEquals(0, JdbcTestUtils.countRowsInTable(jdbcTemplate, "exams"));
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        UUID examId = insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);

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
        // 1. Precondiciones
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
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId1 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID appointmentId2 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(2));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);

        insertTestExam(jdbcTemplate, appointmentId1, patientId, medicId, BLOOD_TEST_DESC, BLOOD_TEST_TYPE, orderFolderId, resultFolderId);
        insertTestExam(jdbcTemplate, appointmentId2, patientId, medicId, XRAY_DESC, XRAY_TYPE, orderFolderId, resultFolderId);
        
        UUID otherPatientUserId = insertTestUser(jdbcTemplate, OTHER_PATIENT_ID, FIRST, LAST, OTHER_PATIENT_EMAIL, OTHER_PATIENT_MOBILE);
        UUID otherPatientId = insertTestPatient(jdbcTemplate, otherPatientUserId, OTHER_PATIENT_AFFILIATE, OTHER_PATIENT_INSURANCE, PATIENT_PLAN_B);
        UUID otherAppointmentId = insertTestAppointment(jdbcTemplate, medicId, otherPatientId, LocalDateTime.now().plusDays(3));
        insertTestExam(jdbcTemplate, otherAppointmentId, otherPatientId, medicId, OTHER_EXAM_DESC, OTHER_TYPE, orderFolderId, resultFolderId);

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
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);
        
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
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId1 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID appointmentId2 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(2));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        String specificType = BLOOD_TEST_TYPE;
        insertTestExam(jdbcTemplate, appointmentId1, patientId, medicId, "Blood test 1", specificType, orderFolderId, resultFolderId);
        insertTestExam(jdbcTemplate, appointmentId2, patientId, medicId, "Blood test 2", specificType, orderFolderId, resultFolderId);
        
        UUID appointmentId3 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(3));
        insertTestExam(jdbcTemplate, appointmentId3, patientId, medicId, XRAY_DESC, XRAY_TYPE, orderFolderId, resultFolderId);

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
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);

        // 2. Ejercitar la class under test
        List<Exam> exams = examDao.findAll(null, null, INVALID_TYPE);

        //3. Postcondiciones
        assertNotNull(exams);
        assertEquals(0, exams.size());
    }


    @Rollback
    @Test
    public void testGetResultsFolderId(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        UUID examId = insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);

        // 2. Ejercitar la class under test
        UUID retrievedResultFolderId = examDao.getResultsFolderId(examId);

        //3. Postcondiciones
        assertNotNull(retrievedResultFolderId);
        assertEquals(resultFolderId, retrievedResultFolderId);
    }

    @Rollback
    @Test
    public void testFindExamsWithMultipleFilters(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        UUID appointmentId1 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID appointmentId2 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(2));
        
        String targetType = BLOOD_TEST_TYPE;
        UUID targetExamId = insertTestExam(jdbcTemplate, appointmentId1, patientId, medicId, TARGET_EXAM_DESC, targetType, orderFolderId, resultFolderId);
        insertTestExam(jdbcTemplate, appointmentId2, patientId, medicId, "Different type", XRAY_TYPE, orderFolderId, resultFolderId);
        
        UUID otherPatientUserId = insertTestUser(jdbcTemplate, THIRD_PATIENT_ID, FIRST, LAST, THIRD_PATIENT_EMAIL, THIRD_PATIENT_MOBILE);
        UUID otherPatientId = insertTestPatient(jdbcTemplate, otherPatientUserId, THIRD_PATIENT_AFFILIATE, THIRD_PATIENT_INSURANCE, PATIENT_PLAN_C);
        UUID otherAppointmentId = insertTestAppointment(jdbcTemplate, medicId, otherPatientId, LocalDateTime.now().plusDays(3));
        insertTestExam(jdbcTemplate, otherAppointmentId, otherPatientId, medicId, "Other patient exam", targetType, orderFolderId, resultFolderId);

        // 2. Ejercitar la class under test
        List<Exam> result = examDao.findAll(appointmentId1, patientId, targetType);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.size());
        Exam exam = result.get(0);
        assertEquals(targetExamId, exam.getId());
        assertEquals(patientId, exam.getPatient().getId());
        assertEquals(targetType, exam.getType());
        assertEquals(TARGET_EXAM_DESC, exam.getDescription());
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        for (int i = 1; i <= 5; i++) {
            UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(i));
            insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, "Exam " + i, "Type " + i, orderFolderId, resultFolderId);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Exam> page1 = examDao.findAllPaginated(null, patientId, null, 1, 2, null);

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
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        for (int i = 1; i <= 5; i++) {
            UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(i));
            insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, "Exam " + i, "Type " + i, orderFolderId, resultFolderId);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Exam> page2 = examDao.findAllPaginated(null, patientId, null, 2, 2, null);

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
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        for (int i = 1; i <= 5; i++) {
            UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(i));
            insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, "Exam " + i, "Type " + i, orderFolderId, resultFolderId);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Exam> page3 = examDao.findAllPaginated(null, patientId, null, 3, 2, null);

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
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT1_EMAIL, PATIENT_MOBILE);
        UUID patientId1 = insertTestPatient(jdbcTemplate, patientUserId1, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID patientUserId2 = insertTestUser(jdbcTemplate, OTHER_PATIENT_ID, FIRST, LAST, PATIENT2_EMAIL, OTHER_PATIENT_MOBILE);
        UUID patientId2 = insertTestPatient(jdbcTemplate, patientUserId2, OTHER_PATIENT_AFFILIATE, OTHER_PATIENT_INSURANCE, PATIENT_PLAN_B);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        for (int i = 1; i <= 7; i++) {
            UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId1, LocalDateTime.now().plusDays(i));
            insertTestExam(jdbcTemplate, appointmentId, patientId1, medicId, "Patient1 Exam " + i, "Type " + i, orderFolderId, resultFolderId);
        }
        
        for (int i = 1; i <= 3; i++) {
            UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId2, LocalDateTime.now().plusDays(i + 10));
            insertTestExam(jdbcTemplate, appointmentId, patientId2, medicId, "Patient2 Exam " + i, "Type " + i, orderFolderId, resultFolderId);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Exam> page1 = examDao.findAllPaginated(null, patientId1, null, 1, 3, null);

        // 3. Postcondiciones
        assertNotNull(page1);
        assertEquals(3, page1.getItems().size());
        assertEquals(7, page1.getTotalItems());
        assertEquals(3, page1.getTotalPages());
        assertEquals(1, page1.getCurrentPage());
        assertTrue(page1.getItems().stream().allMatch(e -> e.getPatient().getId().equals(patientId1)));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage2(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER,  FIRST, LAST,PATIENT1_EMAIL, PATIENT_MOBILE);
        UUID patientId1 = insertTestPatient(jdbcTemplate, patientUserId1, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID patientUserId2 = insertTestUser(jdbcTemplate, OTHER_PATIENT_ID, FIRST, LAST, PATIENT2_EMAIL, OTHER_PATIENT_MOBILE);
        UUID patientId2 = insertTestPatient(jdbcTemplate, patientUserId2, OTHER_PATIENT_AFFILIATE, OTHER_PATIENT_INSURANCE, PATIENT_PLAN_B);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);

        for (int i = 1; i <= 7; i++) {
            UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId1, LocalDateTime.now().plusDays(i));
            insertTestExam(jdbcTemplate, appointmentId, patientId1, medicId, "Patient1 Exam " + i, "Type " + i, orderFolderId, resultFolderId);
        }
        
        for (int i = 1; i <= 3; i++) {
            UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId2, LocalDateTime.now().plusDays(i + 10));
            insertTestExam(jdbcTemplate, appointmentId, patientId2, medicId, "Patient2 Exam " + i, "Type " + i, orderFolderId, resultFolderId);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Exam> page2 = examDao.findAllPaginated(null, patientId1, null, 2, 3, null);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(3, page2.getItems().size());
        assertEquals(7, page2.getTotalItems());
        assertEquals(3, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
        assertTrue(page2.getItems().stream().allMatch(e -> e.getPatient().getId().equals(patientId1)));
    }

    @Rollback
    @Test
    public void testPaginationWithFiltersPage3LastPage(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT1_EMAIL, PATIENT_MOBILE);
        UUID patientId1 = insertTestPatient(jdbcTemplate, patientUserId1, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID patientUserId2 = insertTestUser(jdbcTemplate, OTHER_PATIENT_ID,  FIRST, LAST,PATIENT2_EMAIL, OTHER_PATIENT_MOBILE);
        UUID patientId2 = insertTestPatient(jdbcTemplate, patientUserId2, OTHER_PATIENT_AFFILIATE, OTHER_PATIENT_INSURANCE, PATIENT_PLAN_B);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        for (int i = 1; i <= 7; i++) {
            UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId1, LocalDateTime.now().plusDays(i));
            insertTestExam(jdbcTemplate, appointmentId, patientId1, medicId, "Patient1 Exam " + i, "Type " + i, orderFolderId, resultFolderId);
        }
        
        for (int i = 1; i <= 3; i++) {
            UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId2, LocalDateTime.now().plusDays(i + 10));
            insertTestExam(jdbcTemplate, appointmentId, patientId2, medicId, "Patient2 Exam " + i, "Type " + i, orderFolderId, resultFolderId);
        }

        // 2. Ejercitar la class under test
        PaginatedResult<Exam> page3 = examDao.findAllPaginated(null, patientId1, null, 3, 3, null);

        // 3. Postcondiciones
        assertNotNull(page3);
        assertEquals(1, page3.getItems().size());
        assertEquals(7, page3.getTotalItems());
        assertEquals(3, page3.getTotalPages());
        assertEquals(3, page3.getCurrentPage());
        assertTrue(page3.getItems().stream().allMatch(e -> e.getPatient().getId().equals(patientId1)));
    }

    @Rollback
    @Test
    public void testIsFileOwnedByPatientUsernameSuccess(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        UUID examId = insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);
        
        byte[] testContent = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, orderFolderId, "test-file.pdf", testContent);

        // 2. Ejercitar la class under test
        boolean isOwned = examDao.isFileOwnedByPatientUsername(fileId, PATIENT_EMAIL);

        //3. Postcondiciones
        assertTrue(isOwned);
    }

    @Rollback
    @Test
    public void testIsFileOwnedByPatientUsernameInvalid(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        UUID examId = insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);
        
        byte[] testContent = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, orderFolderId, "test-file.pdf", testContent);
        
        String wrongUsername = "wrong@example.com";

        // 2. Ejercitar la class under test
        boolean isOwned = examDao.isFileOwnedByPatientUsername(fileId, wrongUsername);

        //3. Postcondiciones
        assertFalse(isOwned);
    }

    @Rollback
    @Test
    public void testIsFileOwnedByMedicUsernameSuccess(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        UUID examId = insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);
        
        byte[] testContent = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, resultFolderId, "result-file.pdf", testContent);

        // 2. Ejercitar la class under test
        boolean isOwned = examDao.isFileOwnedByMedicUsername(fileId, EMAIL);

        //3. Postcondiciones
        assertTrue(isOwned);
    }

    @Rollback
    @Test
    public void testIsFileOwnedByMedicUsernameInvalid(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        UUID examId = insertTestExam(jdbcTemplate, appointmentId, patientId, medicId, EXAM_DESCRIPTION, EXAM_TYPE, orderFolderId, resultFolderId);
        
        byte[] testContent = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, resultFolderId, "result-file.pdf", testContent);
        
        String wrongUsername = "wrong@example.com";

        // 2. Ejercitar la class under test
        boolean isOwned = examDao.isFileOwnedByMedicUsername(fileId, wrongUsername);

        //3. Postcondiciones
        assertFalse(isOwned);
    }

    @Rollback
    @Test
    public void testCreateWithAppointment() {
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        Exam exam = new Exam();
        exam.setDescription(EXAM_DESCRIPTION);
        exam.setType(EXAM_TYPE);
        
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
        assertNotNull(createdExam.getAppointment());
        assertEquals(appointmentId, createdExam.getAppointment().getId());
    }

    @Rollback
    @Test
    public void testFindByAppointmentId(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        UUID appointmentId1 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID appointmentId2 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(2));
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);

        insertTestExam(jdbcTemplate, appointmentId1, patientId, medicId, BLOOD_TEST_DESC, BLOOD_TEST_TYPE, orderFolderId, resultFolderId);
        insertTestExam(jdbcTemplate, appointmentId2, patientId, medicId, XRAY_DESC, XRAY_TYPE, orderFolderId, resultFolderId);
        
        insertTestExam(jdbcTemplate, null, patientId, medicId, OTHER_EXAM_DESC, OTHER_TYPE, orderFolderId, resultFolderId);

        // 2. Ejercitar la class under test
        List<Exam> exams = examDao.findAll(appointmentId1, null, null);

        //3. Postcondiciones
        assertNotNull(exams);
        assertEquals(1, exams.size());
        assertEquals(appointmentId1, exams.get(0).getAppointment().getId());
        assertEquals(BLOOD_TEST_DESC, exams.get(0).getDescription());
        assertEquals(BLOOD_TEST_TYPE, exams.get(0).getType());
    }

    @Rollback
    @Test
    public void testCountPendingExamsByMedicSuccess(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        
        UUID patientUserId1 = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId1 = insertTestPatient(jdbcTemplate, patientUserId1, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID patientUserId2 = insertTestUser(jdbcTemplate, OTHER_PATIENT_ID, FIRST, LAST, OTHER_PATIENT_EMAIL, OTHER_PATIENT_MOBILE);
        UUID patientId2 = insertTestPatient(jdbcTemplate, patientUserId2, OTHER_PATIENT_AFFILIATE, OTHER_PATIENT_INSURANCE, PATIENT_PLAN_B);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        UUID appointmentId1 = insertTestAppointment(jdbcTemplate, medicId, patientId1, LocalDateTime.now().plusDays(1));
        UUID appointmentId2 = insertTestAppointment(jdbcTemplate, medicId, patientId2, LocalDateTime.now().plusDays(2));
        UUID appointmentId3 = insertTestAppointment(jdbcTemplate, medicId, patientId1, LocalDateTime.now().plusDays(3));
        
        UUID examId1 = insertTestExam(jdbcTemplate, appointmentId1, patientId1, medicId, "Pending exam 1", BLOOD_TEST_TYPE, orderFolderId, resultFolderId);
        UUID examId2 = insertTestExam(jdbcTemplate, appointmentId2, patientId2, medicId, "Pending exam 2", XRAY_TYPE, orderFolderId, resultFolderId);
        UUID examId3 = insertTestExam(jdbcTemplate, appointmentId3, patientId1, medicId, "Pending exam 3", OTHER_TYPE, orderFolderId, resultFolderId);
        
        UUID completedResultFolderId = insertTestFolder(jdbcTemplate);
        UUID appointmentId4 = insertTestAppointment(jdbcTemplate, medicId, patientId1, LocalDateTime.now().plusDays(4));
        UUID examId4 = insertTestExam(jdbcTemplate, appointmentId4, patientId1, medicId, "Completed exam", BLOOD_TEST_TYPE, orderFolderId, completedResultFolderId);
        
        byte[] resultContent = "Test result file".getBytes();
        insertTestFile(jdbcTemplate, completedResultFolderId, "result.pdf", resultContent);

        // 2. Ejercitar la class under test
        long pendingCount = examDao.countPendingExamsByMedic(medicId);

        // 3. Postcondiciones
        assertEquals(3, pendingCount);
    }

    @Rollback
    @Test
    public void testCountPendingExamsByMedicNone(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        UUID appointmentId1 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID appointmentId2 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(2));
        
        UUID examId1 = insertTestExam(jdbcTemplate, appointmentId1, patientId, medicId, "Completed exam 1", BLOOD_TEST_TYPE, orderFolderId, resultFolderId);
        UUID examId2 = insertTestExam(jdbcTemplate, appointmentId2, patientId, medicId, "Completed exam 2", XRAY_TYPE, orderFolderId, resultFolderId);
        
        byte[] resultContent1 = "Test result file 1".getBytes();
        byte[] resultContent2 = "Test result file 2".getBytes();
        insertTestFile(jdbcTemplate, resultFolderId, "result1.pdf", resultContent1);
        insertTestFile(jdbcTemplate, resultFolderId, "result2.pdf", resultContent2);

        // 2. Ejercitar la class under test
        long pendingCount = examDao.countPendingExamsByMedic(medicId);

        // 3. Postcondiciones
        assertEquals(0, pendingCount);
    }

    @Rollback
    @Test
    public void testCountPendingExamsByPatientSuccess(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        UUID appointmentId1 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID appointmentId2 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(2));
        
        UUID examId1 = insertTestExam(jdbcTemplate, appointmentId1, patientId, medicId, "Pending exam 1", BLOOD_TEST_TYPE, orderFolderId, resultFolderId);
        UUID examId2 = insertTestExam(jdbcTemplate, appointmentId2, patientId, medicId, "Pending exam 2", XRAY_TYPE, orderFolderId, resultFolderId);
        
        UUID completedResultFolderId = insertTestFolder(jdbcTemplate);
        UUID appointmentId3 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(3));
        UUID examId3 = insertTestExam(jdbcTemplate, appointmentId3, patientId, medicId, "Completed exam", OTHER_TYPE, orderFolderId, completedResultFolderId);
        
        byte[] resultContent = "Test result file".getBytes();
        insertTestFile(jdbcTemplate, completedResultFolderId, "result.pdf", resultContent);

        // 2. Ejercitar la class under test
        long pendingCount = examDao.countPendingExamsByPatient(patientId);

        // 3. Postcondiciones
        assertEquals(2, pendingCount);
    }

    @Rollback
    @Test
    public void testCountPendingExamsByPatientNone(){
        // 1. Precondiciones
        UUID userId = insertTestUser(jdbcTemplate, ID_NUMBER, FIRST, LAST, EMAIL, MOBILE);
        UUID medicId = insertTestMedic(jdbcTemplate, userId, LICENSE_NUMBER, SPECIALTY);
        UUID patientUserId = insertTestUser(jdbcTemplate, PATIENT_ID_NUMBER, FIRST, LAST, PATIENT_EMAIL, PATIENT_MOBILE);
        UUID patientId = insertTestPatient(jdbcTemplate, patientUserId, PATIENT_AFFILIATE, PATIENT_INSURANCE, PATIENT_PLAN_A);
        
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);
        
        UUID appointmentId1 = insertTestAppointment(jdbcTemplate, medicId, patientId, LocalDateTime.now().plusDays(1));
        UUID examId1 = insertTestExam(jdbcTemplate, appointmentId1, patientId, medicId, "Completed exam", BLOOD_TEST_TYPE, orderFolderId, resultFolderId);
        
        byte[] resultContent = "Test result file".getBytes();
        insertTestFile(jdbcTemplate, resultFolderId, "result.pdf", resultContent);

        // 2. Ejercitar la class under test
        long pendingCount = examDao.countPendingExamsByPatient(patientId);

        // 3. Postcondiciones
        assertEquals(0, pendingCount);
    }
}
