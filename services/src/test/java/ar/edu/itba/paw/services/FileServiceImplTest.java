package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class FileServiceImplTest {

    private static final UUID FOLDER_ID = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
    private static final UUID FILE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final String FILENAME = "test-file.pdf";
    private static final byte[] FILE_CONTENT = "Test file content".getBytes();

    @InjectMocks
    private FileServiceImpl fileService;
    
    @Mock
    private FileDao fileDaoMock;

    @Test
    public void testCreateFolderSuccess(){
        // 1. Precondiciones
        when(fileDaoMock.createFolder()).thenReturn(FOLDER_ID);

        // 2. Ejercitar la class under class
        UUID folderId = fileService.createFolder();

        // 3. Postcondiciones
        assertNotNull(folderId);
        assertEquals(FOLDER_ID, folderId);
    }

    @Test
    public void testFindByIdSuccess(){
        // 1. Precondiciones
        File file = new File(FILENAME, FILE_CONTENT);
        file.setId(FILE_ID);
        file.setFolderId(FOLDER_ID);
        
        when(fileDaoMock.findById(FILE_ID)).thenReturn(file);

        // 2. Ejercitar la class under class
        File foundFile = fileService.findById(FILE_ID);

        // 3. Postcondiciones
        assertNotNull(foundFile);
        assertEquals(FILE_ID, foundFile.getId());
        assertEquals(FILENAME, foundFile.getFilename());
        assertArrayEquals(FILE_CONTENT, foundFile.getFile());
    }

    @Test
    public void testFindByIdNotFound(){
        // 1. Precondiciones
        UUID nonExistentId = UUID.randomUUID();
        when(fileDaoMock.findById(nonExistentId)).thenReturn(null);

        // 2. Ejercitar la class under class
        File foundFile = fileService.findById(nonExistentId);

        // 3. Postcondiciones
        assertNull(foundFile);
    }

    @Test
    public void testCreateSuccess(){
        // 1. Precondiciones
        File inputFile = new File(FILENAME, FILE_CONTENT);
        File createdFile = new File(FILENAME, FILE_CONTENT);
        createdFile.setId(FILE_ID);
        createdFile.setFolderId(FOLDER_ID);

        when(fileDaoMock.create(org.mockito.ArgumentMatchers.any(File.class))).thenReturn(createdFile);

        // 2. Ejercitar la class under class
        File result = fileService.create(FOLDER_ID, inputFile);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(FILENAME, result.getFilename());
        assertArrayEquals(FILE_CONTENT, result.getFile());
        assertEquals(FOLDER_ID, result.getFolderId());
    }

    @Test
    public void testCreateWithNullFolderId(){
        // 1. Precondiciones
        File file = new File(FILENAME, FILE_CONTENT);

        // 2. Ejercitar la class under class y 3. Postcondiciones
        try {
            fileService.create(null, file);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Folder id is required", e.getMessage());
        }
    }

    @Test
    public void testCreateWithNullFilename(){
        // 1. Precondiciones
        File file = new File(null, FILE_CONTENT);

        // 2. Ejercitar la class under class y 3. Postcondiciones
        try {
            fileService.create(FOLDER_ID, file);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Filename is required", e.getMessage());
        }
    }

    @Test
    public void testCreateWithEmptyFilename(){
        // 1. Precondiciones
        File file = new File("", FILE_CONTENT);

        // 2. Ejercitar la class under class y 3. Postcondiciones
        try {
            fileService.create(FOLDER_ID, file);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Filename is required", e.getMessage());
        }
    }

    @Test
    public void testCreateWithNullFileContent(){
        // 1. Precondiciones
        File file = new File(FILENAME, null);

        // 2. Ejercitar la class under class y 3. Postcondiciones
        try {
            fileService.create(FOLDER_ID, file);
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("File is required", e.getMessage());
        }
    }

    @Test
    public void testCreateMultipleFiles(){
        // 1. Precondiciones
        File file1 = new File("file1.pdf", "Content 1".getBytes());
        File file2 = new File("file2.pdf", "Content 2".getBytes());
        List<File> inputFiles = List.of(file1, file2);

        File createdFile1 = new File("file1.pdf", "Content 1".getBytes());
        createdFile1.setId(UUID.randomUUID());
        createdFile1.setFolderId(FOLDER_ID);

        File createdFile2 = new File("file2.pdf", "Content 2".getBytes());
        createdFile2.setId(UUID.randomUUID());
        createdFile2.setFolderId(FOLDER_ID);

        when(fileDaoMock.create(org.mockito.ArgumentMatchers.any(File.class)))
                .thenReturn(createdFile1)
                .thenReturn(createdFile2);

        // 2. Ejercitar la class under class
        List<File> results = fileService.create(FOLDER_ID, inputFiles);

        // 3. Postcondiciones
        assertNotNull(results);
        assertEquals(2, results.size());
        assertEquals("file1.pdf", results.get(0).getFilename());
        assertEquals("file2.pdf", results.get(1).getFilename());
    }

    @Test
    public void testDeleteSuccess(){
        // 1. Precondiciones
        UUID fileId = UUID.randomUUID();

        // 2. Ejercitar la class under class
        fileService.delete(fileId);

        // 3. Postcondiciones - verify dao.delete was called
        verify(fileDaoMock).delete(fileId);
    }

}
