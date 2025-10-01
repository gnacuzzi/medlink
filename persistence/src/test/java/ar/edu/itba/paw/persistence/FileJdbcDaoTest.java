package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.UserDao;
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

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {TestConfig.class})
@Transactional
public class FileJdbcDaoTest {

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private FileDao fileDao;

    @Autowired
    private DataSource ds;

    // Test constants
    private static final String FILENAME = "test-document.pdf";
    private static final byte[] FILE_CONTENT = "Test file content for PDF document".getBytes();
    private static final String FILENAME_2 = "test-image.jpg";
    private static final byte[] FILE_CONTENT_2 = "Test image content".getBytes();

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    private UUID insertTestFolder() {
        UUID folderId = UUID.randomUUID();
        String folderSql = "INSERT INTO folders (id) VALUES (?)";
        
        try {
            PreparedStatement ps = jdbcTemplate.getDataSource().getConnection().prepareStatement(folderSql);
            ps.setString(1, folderId.toString());
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        
        return folderId;
    }

    private UUID insertTestFile(UUID folderId, String filename, byte[] content) {
        UUID fileId = UUID.randomUUID();
        String fileSql = "INSERT INTO folder_files (id, folder_id, filename, file) VALUES (?, ?, ?, ?)";
        
        try {
            PreparedStatement ps = jdbcTemplate.getDataSource().getConnection().prepareStatement(fileSql);
            ps.setString(1, fileId.toString());
            ps.setString(2, folderId.toString());
            ps.setString(3, filename);
            ps.setBytes(4, content);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        
        return fileId;
    }


    @Rollback
    @Test
    public void testCreate(){
        // 1. Precondiciones - Insert folder directly
        UUID folderId = insertTestFolder();
        File file = new File(FILENAME, FILE_CONTENT);
        file.setFolderId(folderId);

        // 2. Ejercitar la class under test
        File createdFile = fileDao.create(file);

        //3. Postcondiciones
        assertNotNull(createdFile);
        assertEquals(FILENAME, createdFile.getFilename());
        assertArrayEquals(FILE_CONTENT, createdFile.getFile());
        assertEquals(folderId, createdFile.getFolderId());
    }

    @Rollback
    @Test
    public void testCreateFolder(){
        // 1. Precondiciones - No setup needed for folder creation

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
    }

    @Rollback
    @Test
    public void testDelete(){
        // 1. Precondiciones - Insert test file directly
        UUID folderId = insertTestFolder();
        UUID fileId = insertTestFile(folderId, FILENAME, FILE_CONTENT);
        Integer countBefore = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM folder_files WHERE id = ?", 
            Integer.class, 
            fileId.toString()
        );
        assertEquals(Integer.valueOf(1), countBefore);

        // 2. Ejercitar la class under test
        fileDao.delete(fileId);

        //3. Postcondiciones - File should be deleted
        Integer countAfter = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM folder_files WHERE id = ?", 
            Integer.class, 
            fileId.toString()
        );
        assertEquals(Integer.valueOf(0), countAfter);
    }

    @Rollback
    @Test
    public void testFindById(){
        // 1. Precondiciones - Insert test file directly
        UUID folderId = insertTestFolder();
        UUID fileId = insertTestFile(folderId, FILENAME, FILE_CONTENT);

        // 2. Ejercitar la class under test
        File foundFile = fileDao.findById(fileId);

        //3. Postcondiciones
        assertNotNull(foundFile);
        assertEquals(fileId, foundFile.getId());
        assertEquals(folderId, foundFile.getFolderId());
        assertEquals(FILENAME, foundFile.getFilename());
        assertArrayEquals(FILE_CONTENT, foundFile.getFile());
    }

}
