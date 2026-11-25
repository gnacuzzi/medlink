package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.FileCollectionRole;
import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.ExamNotFoundException;
import ar.edu.itba.paw.model.exceptions.FileNotFoundException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.PrescriptionNotFoundException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class FileServiceImplTest {

    private static final UUID PATIENT_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final AuthenticatedActor PATIENT =
            new AuthenticatedActor(PATIENT_ID, AuthenticatedActor.Role.PATIENT);

    @Mock
    private FileDao fileDao;

    @InjectMocks
    private FileServiceImpl fileService;

    @Test
    public void findByExamReturnsRequestedPageAfterOwnershipCheck() {
        final UUID examId = UUID.randomUUID();
        final File order = new File("order.pdf", validPdf());
        order.setId(UUID.randomUUID());
        final PaginatedResult<File> expected = new PaginatedResult<>(List.of(order), 11, 10, 2, 2);
        when(fileDao.examExists(examId)).thenReturn(true);
        when(fileDao.canAccessExam(examId, PATIENT)).thenReturn(true);
        when(fileDao.findByExam(examId, FileCollectionRole.ORDER, 2, 10)).thenReturn(expected);

        final PaginatedResult<File> result =
                fileService.findByExam(examId, FileCollectionRole.ORDER, 2, 10, PATIENT);

        assertEquals(List.of(order.getId()), result.getItems().stream().map(File::getId).toList());
        assertEquals(11, result.getTotalItems());
        assertEquals(10, result.getPageSize());
        assertEquals(2, result.getCurrentPage());
        assertEquals(2, result.getTotalPages());
    }

    @Test
    public void findByExamRejectsActorThatDoesNotOwnParent() {
        final UUID examId = UUID.randomUUID();
        when(fileDao.examExists(examId)).thenReturn(true);
        when(fileDao.canAccessExam(examId, PATIENT)).thenReturn(false);

        assertThrows(ForbiddenOperationException.class,
                () -> fileService.findByExam(examId, null, 1, 10, PATIENT));
    }

    @Test
    public void findByExamReportsMissingParent() {
        final UUID examId = UUID.randomUUID();
        when(fileDao.examExists(examId)).thenReturn(false);

        assertThrows(ExamNotFoundException.class,
                () -> fileService.findByExam(examId, null, 1, 10, PATIENT));
    }

    @Test
    public void findByIdDoesNotExposeUnownedFile() {
        final UUID fileId = UUID.randomUUID();
        when(fileDao.canAccess(fileId, PATIENT)).thenReturn(false);
        File unowned = new File("private.pdf", validPdf());
        unowned.setId(fileId);
        lenient().when(fileDao.findById(fileId)).thenReturn(Optional.of(unowned));

        assertEquals(Optional.empty(), fileService.findById(fileId, PATIENT));
    }

    @Test
    public void findByIdReturnsOwnedFile() {
        final UUID fileId = UUID.randomUUID();
        final File expected = new File();
        expected.setId(fileId);
        when(fileDao.canAccess(fileId, PATIENT)).thenReturn(true);
        when(fileDao.findById(fileId)).thenReturn(Optional.of(expected));

        final Optional<File> result = fileService.findById(fileId, PATIENT);

        assertTrue(result.isPresent());
        assertSame(expected, result.get());
    }

    @Test
    public void findByPrescriptionReturnsAuthorizedPage() {
        final UUID prescriptionId = UUID.randomUUID();
        final PaginatedResult<File> expected = new PaginatedResult<>(List.of(new File()), 1, 10, 1, 1);
        when(fileDao.prescriptionExists(prescriptionId)).thenReturn(true);
        when(fileDao.canAccessPrescription(prescriptionId, PATIENT)).thenReturn(true);
        when(fileDao.findByPrescription(prescriptionId, 1, 10)).thenReturn(expected);

        final PaginatedResult<File> result = fileService.findByPrescription(prescriptionId, 1, 10, PATIENT);

        assertSame(expected, result);
    }

    @Test
    public void findByPrescriptionReportsMissingParent() {
        final UUID prescriptionId = UUID.randomUUID();
        when(fileDao.prescriptionExists(prescriptionId)).thenReturn(false);

        assertThrows(PrescriptionNotFoundException.class,
                () -> fileService.findByPrescription(prescriptionId, 1, 10, PATIENT));
    }

    @Test
    public void canAccessReturnsTrueForOwnedFile() {
        final UUID fileId = UUID.randomUUID();
        when(fileDao.canAccess(fileId, PATIENT)).thenReturn(true);

        final boolean result = fileService.canAccess(fileId, PATIENT);

        assertTrue(result);
    }

    @Test
    public void canAccessReturnsFalseForUnownedFile() {
        final UUID fileId = UUID.randomUUID();
        when(fileDao.canAccess(fileId, PATIENT)).thenReturn(false);

        final boolean result = fileService.canAccess(fileId, PATIENT);

        assertFalse(result);
    }

    @Test
    public void createStagedFileStoresSanitizedFileInNewFolder() {
        final Map<UUID, List<File>> folders = givenStagingFolders();
        final byte[] pdf = validPdf();

        final File result = fileService.createStagedFile("../report\".pdf", pdf);

        assertEquals(1, folders.size());
        List<File> files = folders.get(result.getFolderId());
        assertNotNull(files);
        assertEquals(1, files.size());
        assertEquals(result.getId(), files.get(0).getId());
        assertEquals("report_.pdf", files.get(0).getFilename());
        assertArrayEquals(pdf, files.get(0).getFile());
    }

    @Test
    public void createStagedFileRejectsExtensionContentMismatchBeforeCreatingFolder() {
        final Map<UUID, List<File>> folders = givenStagingFolders();
        assertThrows(InvalidParameterException.class,
                () -> fileService.createStagedFile("not-really.pdf", "plain text".getBytes()));

        assertTrue(folders.isEmpty());
    }

    @Test
    public void createStagedFileHasSingleTransactionalBoundaryEvenWhenFileInsertFails() throws Exception {
        final UUID folderId = UUID.randomUUID();
        final byte[] png = validPng();
        when(fileDao.createFolder()).thenReturn(folderId);
        when(fileDao.create(folderId, "scan.png", png)).thenThrow(new IllegalStateException("insert failed"));

        assertThrows(IllegalStateException.class, () -> fileService.createStagedFile("scan.png", png));

        final Method method = FileServiceImpl.class
                .getMethod("createStagedFile", String.class, byte[].class);
        assertNotNull(method.getAnnotation(Transactional.class));
    }

    @Test
    public void createStagedFileRejectsOversizedContentBeforeCreatingFolder() {
        final Map<UUID, List<File>> folders = givenStagingFolders();
        final byte[] oversized = new byte[FileService.MAX_UPLOAD_SIZE_BYTES + 1];

        assertThrows(InvalidParameterException.class,
                () -> fileService.createStagedFile("large.pdf", oversized));

        assertTrue(folders.isEmpty());
    }

    @Test
    public void createStagedFileRejectsGenericZipRenamedAsDocx() {
        final Map<UUID, List<File>> folders = givenStagingFolders();
        final byte[] genericZip = new byte[]{'P', 'K', 3, 4, 0, 0, 0, 0};

        assertThrows(InvalidParameterException.class,
                () -> fileService.createStagedFile("fake.docx", genericZip));

        assertTrue(folders.isEmpty());
    }

    @Test
    public void createStagedFileAcceptsWordOpenXmlPackage() throws IOException {
        final UUID folderId = UUID.randomUUID();
        final byte[] docx = validDocx();
        final File expected = new File("report.docx", docx);
        when(fileDao.createFolder()).thenReturn(folderId);
        when(fileDao.create(folderId, "report.docx", docx)).thenReturn(expected);

        final File result = fileService.createStagedFile("report.docx", docx);

        assertSame(expected, result);
    }

    @Test
    public void discardStagedFilesRemovesAllRequestedFiles() {
        final UUID first = UUID.randomUUID();
        final UUID second = UUID.randomUUID();
        final UUID unrelated = UUID.randomUUID();
        final Set<UUID> staging = givenStagedFiles(first, second, unrelated);

        fileService.discardStagedFiles(List.of(first, second));

        assertEquals(Set.of(unrelated), staging);
    }

    @Test
    public void discardStagedFilesRejectsDuplicateIdsBeforeDeleting() {
        final UUID id = UUID.randomUUID();
        final Set<UUID> staging = givenStagedFiles(id);

        assertThrows(InvalidParameterException.class,
                () -> fileService.discardStagedFiles(List.of(id, id)));

        assertEquals(Set.of(id), staging);
    }

    @Test
    public void discardStagedFilesDoesNotDeleteAnythingWhenValidationFails() {
        final UUID valid = UUID.randomUUID();
        final UUID missing = UUID.randomUUID();
        final Set<UUID> staging = givenStagedFiles(valid);

        assertThrows(FileNotFoundException.class,
                () -> fileService.discardStagedFiles(List.of(valid, missing)));

        assertEquals(Set.of(valid), staging);
    }

    @Test
    public void cleanupExpiredStagingUsesTwentyFourHourCutoff() {
        final UUID expired = UUID.randomUUID();
        final UUID recent = UUID.randomUUID();
        final LocalDateTime boundary = LocalDateTime.now().minusHours(24);
        final Map<UUID, LocalDateTime> staging = new HashMap<>(Map.of(
                expired, boundary.minusMinutes(1), recent, boundary.plusMinutes(1)));
        when(fileDao.deleteExpiredStaging(any(LocalDateTime.class))).thenAnswer(invocation -> {
            LocalDateTime cutoff = invocation.getArgument(0);
            int before = staging.size();
            staging.values().removeIf(createdAt -> createdAt.isBefore(cutoff));
            return before - staging.size();
        });

        final int deleted = fileService.cleanupExpiredStaging();

        assertEquals(1, deleted);
        assertEquals(Set.of(recent), staging.keySet());
    }

    private Map<UUID, List<File>> givenStagingFolders() {
        Map<UUID, List<File>> folders = new HashMap<>();
        lenient().when(fileDao.createFolder()).thenAnswer(invocation -> {
            UUID folderId = UUID.randomUUID();
            folders.put(folderId, new ArrayList<>());
            return folderId;
        });
        lenient().when(fileDao.create(any(UUID.class), anyString(), any(byte[].class))).thenAnswer(invocation -> {
            UUID folderId = invocation.getArgument(0);
            File file = new File(UUID.randomUUID(), folderId, invocation.getArgument(1), invocation.getArgument(2),
                    null, null);
            folders.get(folderId).add(file);
            return file;
        });
        return folders;
    }

    private Set<UUID> givenStagedFiles(UUID... files) {
        Set<UUID> staging = new HashSet<>(List.of(files));
        lenient().when(fileDao.isStaged(any(UUID.class)))
                .thenAnswer(invocation -> staging.contains(invocation.getArgument(0)));
        lenient().when(fileDao.deleteStaged(any(UUID.class)))
                .thenAnswer(invocation -> staging.remove(invocation.getArgument(0)));
        return staging;
    }

    private byte[] validPdf() {
        return "%PDF-1.7\ncontent\n%%EOF".getBytes();
    }

    private byte[] validPng() {
        return new byte[]{
                (byte) 0x89, 'P', 'N', 'G', 0x0d, 0x0a, 0x1a, 0x0a,
                0, 0, 0, 0, 'I', 'E', 'N', 'D', (byte) 0xae, 0x42, 0x60, (byte) 0x82
        };
    }

    private byte[] validDocx() throws IOException {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            for (final String name : List.of("[Content_Types].xml", "_rels/.rels", "word/document.xml")) {
                zip.putNextEntry(new ZipEntry(name));
                zip.write("<xml/>".getBytes());
                zip.closeEntry();
            }
        }
        return bytes.toByteArray();
    }
}
