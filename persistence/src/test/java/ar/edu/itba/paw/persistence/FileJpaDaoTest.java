package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.FileCollectionRole;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

import static ar.edu.itba.paw.persistence.TestUtils.insertTestFile;
import static ar.edu.itba.paw.persistence.TestUtils.insertTestFolder;
import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class FileJpaDaoTest {

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private FileDao fileDao;

    @Autowired
    private DataSource ds;

    @PersistenceContext
    private EntityManager em;

    // Test constants
    private static final String FILENAME = "test-document.pdf";
    private static final byte[] FILE_CONTENT = "Test file content for PDF document".getBytes();

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }


    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones
        UUID folderId = insertTestFolder(jdbcTemplate);

        // 2. Ejercitar la class under test
        File createdFile = fileDao.create(folderId, FILENAME, FILE_CONTENT);
        em.flush();

        //3. Postcondiciones
        assertNotNull(createdFile);
        assertEquals(FILENAME, createdFile.getFilename());
        assertArrayEquals(FILE_CONTENT, createdFile.getFile());
        assertEquals(folderId, createdFile.getFolderId());
        int createdCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "folder_files", "id = '" + createdFile.getId().toString() + "'");
        assertEquals(1, createdCount);
    }

    @Rollback
    @Test
    public void testCreateFolder(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        UUID folderId = fileDao.createFolder();

        //3. Postcondiciones
        assertNotNull(folderId);
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM folders WHERE id = ?",
                Integer.class,
                folderId.toString()
        );
        assertEquals(Integer.valueOf(1), count);
        int folderCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "folders", "id = '" + folderId.toString() + "'");
        assertEquals(1, folderCount);
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones
        UUID folderId = insertTestFolder(jdbcTemplate);
        UUID fileId = insertTestFile(jdbcTemplate, folderId, FILENAME, FILE_CONTENT);
        Integer countBefore = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM folder_files WHERE id = ?",
                Integer.class,
                fileId.toString()
        );
        assertEquals(Integer.valueOf(1), countBefore);

        // 2. Ejercitar la class under test
        fileDao.delete(fileId);
        em.flush();

        //3. Postcondiciones
        Integer countAfter = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM folder_files WHERE id = ?",
                Integer.class,
                fileId.toString()
        );
        assertEquals(Integer.valueOf(0), countAfter);
        int deletedCount = JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "folder_files", "id = '" + fileId.toString() + "'");
        assertEquals(0, deletedCount);
    }

    @Rollback
    @Test
    public void testIsStagedOnlyForFilesWithoutClinicalParent() {
        final UUID stagedFolderId = insertTestFolder(jdbcTemplate);
        final UUID stagedFileId = insertTestFile(jdbcTemplate, stagedFolderId, FILENAME, FILE_CONTENT);
        final UUID attachedFolderId = insertTestFolder(jdbcTemplate);
        final UUID attachedFileId = insertTestFile(jdbcTemplate, attachedFolderId, FILENAME, FILE_CONTENT);
        insertExam(firstId("patients"), firstId("medics"), attachedFolderId, null);

        assertTrue(fileDao.isStaged(stagedFileId));
        assertFalse(fileDao.isStaged(attachedFileId));
    }

    @Rollback
    @Test
    public void testDeleteStagedRemovesFileAndEmptyFolder() {
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID fileId = insertTestFile(jdbcTemplate, folderId, FILENAME, FILE_CONTENT);

        assertTrue(fileDao.deleteStaged(fileId));
        em.flush();

        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(
                jdbcTemplate, "folder_files", "id = '" + fileId + "'"));
        assertEquals(0, JdbcTestUtils.countRowsInTableWhere(
                jdbcTemplate, "folders", "id = '" + folderId + "'"));
    }

    @Rollback
    @Test
    public void testDeleteExpiredStagingKeepsRecentAndAttachedFolders() {
        final UUID expiredFolderId = insertTestFolder(jdbcTemplate);
        final UUID expiredFileId = insertTestFile(jdbcTemplate, expiredFolderId, FILENAME, FILE_CONTENT);
        final UUID recentFolderId = insertTestFolder(jdbcTemplate);
        final UUID recentFileId = insertTestFile(jdbcTemplate, recentFolderId, FILENAME, FILE_CONTENT);
        final UUID attachedFolderId = insertTestFolder(jdbcTemplate);
        final UUID attachedFileId = insertTestFile(jdbcTemplate, attachedFolderId, FILENAME, FILE_CONTENT);
        insertExam(firstId("patients"), firstId("medics"), attachedFolderId, null);
        final LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
        jdbcTemplate.update("UPDATE folders SET created_at = ? WHERE id IN (?, ?)",
                cutoff.minusHours(1), expiredFolderId.toString(), attachedFolderId.toString());
        jdbcTemplate.update("UPDATE folders SET created_at = ? WHERE id = ?",
                cutoff.plusHours(1), recentFolderId.toString());

        final int deletedFolders = fileDao.deleteExpiredStaging(cutoff);
        em.flush();

        assertEquals(1, deletedFolders);
        assertFalse(fileDao.findById(expiredFileId).isPresent());
        assertTrue(fileDao.findById(recentFileId).isPresent());
        assertTrue(fileDao.findById(attachedFileId).isPresent());
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones
        UUID folderId = insertTestFolder(jdbcTemplate);
        UUID fileId = insertTestFile(jdbcTemplate, folderId, FILENAME, FILE_CONTENT);

        // 2. Ejercitar la class under test
        Optional<File> foundFileOpt = fileDao.findById(fileId);

        //3. Postcondiciones
        assertTrue(foundFileOpt.isPresent());
        File foundFile = foundFileOpt.get();
        assertEquals(fileId, foundFile.getId());
        assertEquals(folderId, foundFile.getFolderId());
        assertEquals(FILENAME, foundFile.getFilename());
        assertArrayEquals(FILE_CONTENT, foundFile.getFile());
    }

    @Rollback
    @Test
    public void testExistsAnyInFolder(){
        // 1. Precondiciones
        UUID folderId = insertTestFolder(jdbcTemplate);
        UUID fileId = insertTestFile(jdbcTemplate, folderId, FILENAME, FILE_CONTENT);

        // 2. Ejercitar la class under test
        boolean exists = fileDao.existsAnyInFolder(folderId);

        //3. Postcondiciones
        assertTrue(exists);
    }

    @Rollback
    @Test
    public void testExistsAnyInFolderFalse(){
        // 1. Precondiciones

        // 2. Ejercitar la class under test
        boolean notExists = fileDao.existsAnyInFolder(UUID.randomUUID());

        //3. Postcondiciones
        assertFalse(notExists);
    }

    @Rollback
    @Test
    public void testFindByExamPaginatesInDatabaseAcrossOrderAndResultFolders() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID orderFolderId = insertTestFolder(jdbcTemplate);
        final UUID resultFolderId = insertTestFolder(jdbcTemplate);
        final UUID examId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO exams (id, patient_id, medic_id, description, order_folder_id, result_folder_id)"
                        + " VALUES (?, ?, ?, ?, ?, ?)",
                examId.toString(), patientId.toString(), medicId.toString(), "Pagination exam",
                orderFolderId.toString(), resultFolderId.toString());

        for (int i = 0; i < 15; i++) {
            insertTestFile(jdbcTemplate, orderFolderId, String.format("order-%02d.pdf", i), new byte[]{(byte) i});
        }
        for (int i = 0; i < 4; i++) {
            insertTestFile(jdbcTemplate, resultFolderId, String.format("result-%02d.pdf", i), new byte[]{(byte) i});
        }
        em.clear();

        final PaginatedResult<File> result = fileDao.findByExam(examId, null, 2, 10);

        assertEquals(19, result.getTotalItems());
        assertEquals(2, result.getTotalPages());
        assertEquals(9, result.getItems().size());
        assertTrue(result.getItems().stream().anyMatch(file -> file.getFilename().startsWith("result-")));
    }

    @Rollback
    @Test
    public void testFindByExamFiltersOrderFolder() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID orderFolderId = insertTestFolder(jdbcTemplate);
        final UUID resultFolderId = insertTestFolder(jdbcTemplate);
        final UUID examId = insertExam(patientId, medicId, orderFolderId, resultFolderId);
        insertTestFile(jdbcTemplate, orderFolderId, "order.pdf", FILE_CONTENT);
        insertTestFile(jdbcTemplate, resultFolderId, "result.pdf", FILE_CONTENT);
        em.clear();

        final PaginatedResult<File> result = fileDao.findByExam(examId, FileCollectionRole.ORDER, 1, 10);

        assertEquals(1, result.getTotalItems());
        assertEquals(1, result.getItems().size());
        assertEquals(orderFolderId, result.getItems().get(0).getFolderId());
    }

    @Rollback
    @Test
    public void testFindByExamReturnsEmptyPageForUnknownExam() {
        final PaginatedResult<File> result = fileDao.findByExam(UUID.randomUUID(), null, 1, 10);

        assertEquals(0, result.getTotalItems());
        assertEquals(0, result.getTotalPages());
        assertTrue(result.getItems().isEmpty());
    }

    @Rollback
    @Test
    public void testExamExistsReturnsTrue() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID examId = insertExam(patientId, medicId, folderId, null);

        final boolean exists = fileDao.examExists(examId);

        assertTrue(exists);
    }

    @Rollback
    @Test
    public void testExamExistsReturnsFalse() {
        final boolean exists = fileDao.examExists(UUID.randomUUID());

        assertFalse(exists);
    }

    @Rollback
    @Test
    public void testCanAccessExamReturnsTrueForOwner() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID examId = insertExam(patientId, medicId, folderId, null);
        final AuthenticatedActor patient = new AuthenticatedActor(patientId, AuthenticatedActor.Role.PATIENT);

        final boolean canAccess = fileDao.canAccessExam(examId, patient);

        assertTrue(canAccess);
    }

    @Rollback
    @Test
    public void testCanAccessExamReturnsFalseForStranger() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID examId = insertExam(patientId, medicId, folderId, null);
        final AuthenticatedActor stranger =
                new AuthenticatedActor(UUID.randomUUID(), AuthenticatedActor.Role.PATIENT);

        final boolean canAccess = fileDao.canAccessExam(examId, stranger);

        assertFalse(canAccess);
    }

    @Rollback
    @Test
    public void testFindByPrescriptionPaginatesInDatabase() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID prescriptionId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO prescriptions"
                        + " (id, patient_id, medic_id, frequency, description, prescription_folder_id)"
                        + " VALUES (?, ?, ?, ?, ?, ?)",
                prescriptionId.toString(), patientId.toString(), medicId.toString(), "daily",
                "Pagination prescription", folderId.toString());
        for (int i = 0; i < 13; i++) {
            insertTestFile(jdbcTemplate, folderId, String.format("prescription-%02d.pdf", i), new byte[]{(byte) i});
        }
        em.clear();

        final PaginatedResult<File> result = fileDao.findByPrescription(prescriptionId, 2, 5);

        assertEquals(13, result.getTotalItems());
        assertEquals(3, result.getTotalPages());
        assertEquals(5, result.getItems().size());
    }

    @Rollback
    @Test
    public void testFindByPrescriptionReturnsEmptyPageForUnknownPrescription() {
        final PaginatedResult<File> result = fileDao.findByPrescription(UUID.randomUUID(), 1, 10);

        assertEquals(0, result.getTotalItems());
        assertEquals(0, result.getTotalPages());
        assertTrue(result.getItems().isEmpty());
    }

    @Rollback
    @Test
    public void testPrescriptionExistsReturnsTrue() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID prescriptionId = insertPrescription(patientId, medicId, folderId);

        final boolean exists = fileDao.prescriptionExists(prescriptionId);

        assertTrue(exists);
    }

    @Rollback
    @Test
    public void testPrescriptionExistsReturnsFalse() {
        final boolean exists = fileDao.prescriptionExists(UUID.randomUUID());

        assertFalse(exists);
    }

    @Rollback
    @Test
    public void testCanAccessPrescriptionReturnsTrueForOwner() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID prescriptionId = insertPrescription(patientId, medicId, folderId);
        final AuthenticatedActor medic = new AuthenticatedActor(medicId, AuthenticatedActor.Role.MEDIC);

        final boolean canAccess = fileDao.canAccessPrescription(prescriptionId, medic);

        assertTrue(canAccess);
    }

    @Rollback
    @Test
    public void testCanAccessPrescriptionReturnsFalseForStranger() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID prescriptionId = insertPrescription(patientId, medicId, folderId);
        final AuthenticatedActor stranger =
                new AuthenticatedActor(UUID.randomUUID(), AuthenticatedActor.Role.MEDIC);

        final boolean canAccess = fileDao.canAccessPrescription(prescriptionId, stranger);

        assertFalse(canAccess);
    }

    @Rollback
    @Test
    public void testCanAccessFileReturnsTrueForParentOwner() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID fileId = insertTestFile(jdbcTemplate, folderId, FILENAME, FILE_CONTENT);
        insertExam(patientId, medicId, folderId, null);
        final AuthenticatedActor patient = new AuthenticatedActor(patientId, AuthenticatedActor.Role.PATIENT);

        final boolean canAccess = fileDao.canAccess(fileId, patient);

        assertTrue(canAccess);
    }

    @Rollback
    @Test
    public void testCanAccessFileReturnsFalseForStranger() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID fileId = insertTestFile(jdbcTemplate, folderId, FILENAME, FILE_CONTENT);
        insertExam(patientId, medicId, folderId, null);
        final AuthenticatedActor stranger =
                new AuthenticatedActor(UUID.randomUUID(), AuthenticatedActor.Role.PATIENT);

        final boolean canAccess = fileDao.canAccess(fileId, stranger);

        assertFalse(canAccess);
    }

    private UUID insertExam(final UUID patientId, final UUID medicId,
                            final UUID orderFolderId, final UUID resultFolderId) {
        final UUID examId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO exams (id, patient_id, medic_id, description, order_folder_id, result_folder_id)"
                        + " VALUES (?, ?, ?, ?, ?, ?)",
                examId.toString(), patientId.toString(), medicId.toString(), "File DAO exam",
                orderFolderId.toString(), resultFolderId == null ? null : resultFolderId.toString());
        return examId;
    }

    private UUID insertPrescription(final UUID patientId, final UUID medicId, final UUID folderId) {
        final UUID prescriptionId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO prescriptions"
                        + " (id, patient_id, medic_id, frequency, description, prescription_folder_id)"
                        + " VALUES (?, ?, ?, ?, ?, ?)",
                prescriptionId.toString(), patientId.toString(), medicId.toString(), "daily",
                "File DAO prescription", folderId.toString());
        return prescriptionId;
    }

    private UUID firstId(final String table) {
        final List<String> ids = jdbcTemplate.queryForList(
                "SELECT CAST(id AS VARCHAR(36)) FROM " + table, String.class);
        assertFalse("Expected seeded rows in " + table, ids.isEmpty());
        return UUID.fromString(ids.get(0));
    }



}
