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

        final PaginatedResult<File> orderOnly = fileDao.findByExam(examId, FileCollectionRole.ORDER, 1, 10);
        assertEquals(15, orderOnly.getTotalItems());
        assertEquals(10, orderOnly.getItems().size());
        assertTrue(orderOnly.getItems().stream().allMatch(file -> file.getFolderId().equals(orderFolderId)));
    }

    @Rollback
    @Test
    public void testParentAndFileOwnershipUsesActorRoleId() {
        final UUID patientId = firstId("patients");
        final UUID medicId = firstId("medics");
        final UUID folderId = insertTestFolder(jdbcTemplate);
        final UUID fileId = insertTestFile(jdbcTemplate, folderId, FILENAME, FILE_CONTENT);
        final UUID examId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO exams (id, patient_id, medic_id, description, order_folder_id)"
                        + " VALUES (?, ?, ?, ?, ?)",
                examId.toString(), patientId.toString(), medicId.toString(), "Ownership exam", folderId.toString());

        final AuthenticatedActor patient = new AuthenticatedActor(patientId, AuthenticatedActor.Role.PATIENT);
        final AuthenticatedActor medic = new AuthenticatedActor(medicId, AuthenticatedActor.Role.MEDIC);
        final AuthenticatedActor stranger =
                new AuthenticatedActor(UUID.randomUUID(), AuthenticatedActor.Role.PATIENT);

        assertTrue(fileDao.canAccessExam(examId, patient));
        assertTrue(fileDao.canAccessExam(examId, medic));
        assertTrue(fileDao.canAccess(fileId, patient));
        assertTrue(fileDao.canAccess(fileId, medic));
        assertFalse(fileDao.canAccessExam(examId, stranger));
        assertFalse(fileDao.canAccess(fileId, stranger));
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

    private UUID firstId(final String table) {
        final List<String> ids = jdbcTemplate.queryForList(
                "SELECT CAST(id AS VARCHAR(36)) FROM " + table, String.class);
        assertFalse("Expected seeded rows in " + table, ids.isEmpty());
        return UUID.fromString(ids.get(0));
    }



}
