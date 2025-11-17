package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.model.File;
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



}
