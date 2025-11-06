package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ExamDao;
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

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.*;
import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class ExamJpaDaoTest {

    private static final String EXAM_DESCRIPTION = "Blood test request";
    private static final String EXAM_TYPE = "LAB";
    private static final String RESULT_RESPONSE = "Normal values";

    private static final String UPDATED_DESCRIPTION = "Updated description";
    private static final String UPDATED_TYPE = "Updated Type";

    private static final String BLOOD_TEST_TYPE = "LAB";
    private static final String INVALID_TYPE = "NonExistentType";

    private static final String BLOOD_TEST_DESC = "Blood test request";
    private static final String TARGET_EXAM_DESC = "Blood test request";

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ExamDao examDao;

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

    private UUID getExamId() {
        return UUID.fromString(
                jdbcTemplate.queryForObject(
                        "SELECT e.id FROM exams e JOIN medics m ON e.medic_id = m.id JOIN users u1 ON m.user_id = u1.id JOIN patients p ON e.patient_id = p.id JOIN users u2 ON p.user_id = u2.id WHERE u1.email = ? AND u2.email = ?",
                        String.class,
                        "albert@example.com",
                        "marie@example.com"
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
    public void testCreate() {
        // 1. Precondiciones
        UUID patientId = getPatientId1();
        UUID medicId = getMedicId1();
        UUID orderFolderId = insertTestFolder(jdbcTemplate);
        UUID resultFolderId = insertTestFolder(jdbcTemplate);

        Exam exam = new Exam();
        exam.setDescription(EXAM_DESCRIPTION);
        exam.setType(EXAM_TYPE);

        Patient patient = new Patient();
        patient.setId(patientId);
        exam.setPatient(patient);

        Medic medic = new Medic();
        medic.setId(medicId);
        exam.setMedic(medic);

        // 2. Ejercitar la class under test
        Exam createdExam = examDao.create(exam, orderFolderId, resultFolderId);
        em.flush();

        //3. Postcondiciones
        assertEquals(4, JdbcTestUtils.countRowsInTable(jdbcTemplate, "exams"));
        int createdCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "exams", "id = '" + createdExam.getId().toString() + "'");
        assertEquals(1, createdCount);
        assertNotNull(createdExam);
        assertNotNull(createdExam.getId());
        assertEquals(EXAM_DESCRIPTION, createdExam.getDescription());
        assertEquals(EXAM_TYPE, createdExam.getType());
        assertEquals(patientId, createdExam.getPatient().getId());
        assertEquals(medicId, createdExam.getMedic().getId());
        Map<String, Object> dbRow = jdbcTemplate.queryForMap(
            "SELECT description, type, patient_id, medic_id FROM exams WHERE id = ?",
            createdExam.getId().toString()
        );
        assertNotNull(dbRow);
        assertEquals(EXAM_DESCRIPTION, dbRow.get("description"));
        assertEquals(EXAM_TYPE, dbRow.get("type"));
        assertEquals(patientId, dbRow.get("patient_id"));
        assertEquals(medicId, dbRow.get("medic_id"));
    }

    @Rollback
    @Test
    public void testUpdate(){
        // 1. Precondiciones
        UUID examId = getExamId();

        Exam updatedExam = new Exam();
        updatedExam.setDescription(UPDATED_DESCRIPTION);
        updatedExam.setType(UPDATED_TYPE);
        updatedExam.setResultResponse(RESULT_RESPONSE);

        // 2. Ejercitar la class under test
        Exam result = examDao.update(examId, updatedExam);
        em.flush();

        //3. Postcondiciones
        assertNotNull(result);
        assertEquals(examId, result.getId());
        assertEquals(UPDATED_DESCRIPTION, result.getDescription());
        assertEquals(UPDATED_TYPE, result.getType());
        assertEquals(RESULT_RESPONSE, result.getResultResponse());
        Map<String, Object> dbRow = jdbcTemplate.queryForMap(
            "SELECT description, type, result_response FROM exams WHERE id = ?",
            examId.toString()
        );
        assertNotNull(dbRow);
        assertEquals(UPDATED_DESCRIPTION, dbRow.get("description"));
        assertEquals(UPDATED_TYPE, dbRow.get("type"));
        assertEquals(RESULT_RESPONSE, dbRow.get("result_response"));
        int updatedCount = JdbcTestUtils.countRowsInTableWhere(
            jdbcTemplate,
            "exams",
            "id = '" + examId.toString() + "' AND description = '" + UPDATED_DESCRIPTION.replace("'", "''") + "' AND type = '" + UPDATED_TYPE.replace("'", "''") + "' AND result_response = '" + RESULT_RESPONSE.replace("'", "''") + "'"
        );
        assertEquals(1, updatedCount);
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        UUID examId = getExamId();

        // 2. Ejercitar la class under test
        examDao.delete(examId);
        em.flush();

        //3. Postcondiciones
        assertEquals(2, JdbcTestUtils.countRowsInTable(jdbcTemplate, "exams"));
        int deletedCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "exams", "id = '" + examId.toString() + "'");
        assertEquals(0, deletedCount);
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        UUID examId = getExamId();
        UUID patientId = getPatientId1();
        UUID medicId = getMedicId1();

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

    @Rollback
    @Test
    public void testFindByPatientId(){
        // 1. Precondiciones
        UUID patientId = getPatientId2();

        // 2. Ejercitar la class under test
        List<Exam> exams = examDao.findAll(null, patientId, null);

        //3. Postcondiciones
        assertNotNull(exams);
        assertEquals(1, exams.size());
        assertTrue(exams.stream().allMatch(e -> e.getPatient().getId().equals(patientId)));
    }

    @Rollback
    @Test
    public void testFindByInvalidPatientId(){
        // 1. Precondiciones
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

        // 2. Ejercitar la class under test
        List<Exam> exams = examDao.findAll(null, null, EXAM_TYPE);

        //3. Postcondiciones
        assertNotNull(exams);
        assertEquals(2, exams.size());
        assertTrue(exams.stream().allMatch(e -> e.getType().equals(EXAM_TYPE)));
    }

    @Rollback
    @Test
    public void testFindByInvalidType(){
        // 1. Precondiciones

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
        UUID examId = getExamId();

        // 2. Ejercitar la class under test
        UUID retrievedResultFolderId = examDao.getResultsFolderId(examId);

        //3. Postcondiciones
        assertNotNull(retrievedResultFolderId);
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000002"), retrievedResultFolderId);
    }

    @Rollback
    @Test
    public void testFindExamsWithMultipleFilters(){
        // 1. Precondiciones
        UUID appointmentId1 = getAppointmentId();
        UUID patientId = getPatientId1();
        UUID targetExamId = getExamId();

        // 2. Ejercitar la class under test
        List<Exam> result = examDao.findAll(appointmentId1, patientId, EXAM_TYPE);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(1, result.size());
        Exam exam = result.get(0);
        assertEquals(targetExamId, exam.getId());
        assertEquals(patientId, exam.getPatient().getId());
        assertEquals(EXAM_TYPE, exam.getType());
        assertEquals(TARGET_EXAM_DESC, exam.getDescription());
    }

    @Rollback
    @Test
    public void testPaginationPage1(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Exam> page1 = examDao.findAllPaginated(null, patientId, null, 1, 1, null);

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
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        PaginatedResult<Exam> page2 = examDao.findAllPaginated(null, patientId, null, 2, 1, null);

        // 3. Postcondiciones
        assertNotNull(page2);
        assertEquals(1, page2.getItems().size());
        assertEquals(2, page2.getTotalItems());
        assertEquals(2, page2.getTotalPages());
        assertEquals(2, page2.getCurrentPage());
    }

    @Rollback
    @Test
    public void testIsFileOwnedByPatientUsernameSuccess(){
        // 1. Precondiciones
        byte[] testContent = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000001"), "test-file.pdf", testContent);

        // 2. Ejercitar la class under test
        boolean isOwned = examDao.isFileOwnedByPatientUsername(fileId, "marie@example.com");

        //3. Postcondiciones
        assertTrue(isOwned);
    }

    @Rollback
    @Test
    public void testIsFileOwnedByPatientUsernameInvalid(){
        // 1. Precondiciones
        byte[] testContent = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000001"), "test-file.pdf", testContent);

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
        byte[] testContent = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000002"), "result-file.pdf", testContent);

        // 2. Ejercitar la class under test
        boolean isOwned = examDao.isFileOwnedByMedicUsername(fileId, "albert@example.com");

        //3. Postcondiciones
        assertTrue(isOwned);
    }

    @Rollback
    @Test
    public void testIsFileOwnedByMedicUsernameInvalid(){
        // 1. Precondiciones
        byte[] testContent = "test file content".getBytes();
        UUID fileId = insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000002"), "result-file.pdf", testContent);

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
        UUID patientId = getPatientId1();
        UUID medicId = getMedicId1();
        UUID appointmentId = getAppointmentId();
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
        em.flush();

        //3. Postcondiciones
        assertEquals(4, JdbcTestUtils.countRowsInTable(jdbcTemplate, "exams"));
        int createdWithApptCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "exams", "id = '" + createdExam.getId().toString() + "'");
        assertEquals(1, createdWithApptCount);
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
        UUID appointmentId1 = getAppointmentId();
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
        UUID medicId = getMedicId1();
        byte[] resultContent = "Test result file".getBytes();
        insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000002"), "result.pdf", resultContent);

        // 2. Ejercitar la class under test
        long pendingCount = examDao.countPendingExamsByMedic(medicId);

        // 3. Postcondiciones
        assertEquals(1, pendingCount);
    }

    @Rollback
    @Test
    public void testCountPendingExamsByMedicNone(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        long pendingCount = examDao.countPendingExamsByMedic(medicId);

        // 3. Postcondiciones
        assertEquals(0, pendingCount);
    }

    @Rollback
    @Test
    public void testCountPendingExamsByPatientSuccess(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        long pendingCount = examDao.countPendingExamsByPatient(patientId);

        // 3. Postcondiciones
        assertEquals(2, pendingCount);
    }

    @Rollback
    @Test
    public void testCountPendingExamsByPatientNone(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();

        // 2. Ejercitar la class under test
        long pendingCount = examDao.countPendingExamsByPatient(patientId);

        // 3. Postcondiciones
        assertEquals(0, pendingCount);
    }

    @Rollback
    @Test
    public void testHasExamBetweenMedicAndPatientTrue(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        boolean hasExam = examDao.hasExamBetweenMedicAndPatient(patientId, "albert@example.com");

        // 3. Postcondiciones
        assertTrue(hasExam);
    }

    @Rollback
    @Test
    public void testHasExamBetweenMedicAndPatientFalse(){
        // 1. Precondiciones
        UUID patientId = getPatientId1();

        // 2. Ejercitar la class under test
        boolean hasExam = examDao.hasExamBetweenMedicAndPatient(patientId, "ava@example.com");

        // 3. Postcondiciones
        assertFalse(hasExam);
    }

    @Rollback
    @Test
    public void testCountPendingObservationsExamsByMedic() {
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        byte[] resultContent = "Test result file".getBytes();
        insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000002"), "result.pdf", resultContent);

        // 2. Ejercitar la class under test
        long pendingObservationsCount = examDao.countPendingObservationsExamsByMedic(medicId);

        // 3. Postcondiciones
        assertEquals(1, pendingObservationsCount);
    }

    @Rollback
    @Test
    public void testFindPendingObservationsExamsByMedic() {
        // 1. Precondiciones
        UUID medicId = getMedicId1();
        byte[] resultContent = "Test result file".getBytes();
        insertTestFile(jdbcTemplate, UUID.fromString("00000000-0000-0000-0000-000000000002"), "result.pdf", resultContent);

        // 2. Ejercitar la class under test
        PaginatedResult<Exam> pendingObservations = examDao.findPendingObservationsExamsByMedic(medicId, 1, 10);

        // 3. Postcondiciones
        assertNotNull(pendingObservations);
        assertEquals(1, pendingObservations.getTotalItems());
        assertEquals(1, pendingObservations.getItems().size());
    }

    @Rollback
    @Test
    public void testUpdateStatus() {
        // 1. Precondiciones
        UUID examId = getExamId();

        // 2. Ejercitar la class under test
        examDao.updateStatus(examId, ar.edu.itba.paw.model.ExamStatus.COMPLETED);
        em.flush();

        // 3. Postcondiciones
        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM exams WHERE id = ?",
                String.class,
                examId.toString()
        );
        assertNotNull(status);
        assertEquals("COMPLETED", status);
        int statusCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "exams", "id = '" + examId.toString() + "' AND status = 'COMPLETED'");
        assertEquals(1, statusCount);
    }


}
