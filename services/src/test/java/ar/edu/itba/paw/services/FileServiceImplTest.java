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
import org.mockito.ArgumentCaptor;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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
    public void findByExamDelegatesRealPaginationAfterOwnershipCheck() {
        final UUID examId = UUID.randomUUID();
        final PaginatedResult<File> expected = new PaginatedResult<>(List.of(new File()), 11, 10, 2, 2);
        when(fileDao.examExists(examId)).thenReturn(true);
        when(fileDao.canAccessExam(examId, PATIENT)).thenReturn(true);
        when(fileDao.findByExam(examId, FileCollectionRole.ORDER, 2, 10)).thenReturn(expected);

        final PaginatedResult<File> result =
                fileService.findByExam(examId, FileCollectionRole.ORDER, 2, 10, PATIENT);

        assertSame(expected, result);
        verify(fileDao).findByExam(examId, FileCollectionRole.ORDER, 2, 10);
    }

    @Test
    public void findByExamRejectsActorThatDoesNotOwnParent() {
        final UUID examId = UUID.randomUUID();
        when(fileDao.examExists(examId)).thenReturn(true);
        when(fileDao.canAccessExam(examId, PATIENT)).thenReturn(false);

        assertThrows(ForbiddenOperationException.class,
                () -> fileService.findByExam(examId, null, 1, 10, PATIENT));

        verify(fileDao, never()).findByExam(any(), any(), anyInt(), anyInt());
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

        assertEquals(Optional.empty(), fileService.findById(fileId, PATIENT));
        verify(fileDao, never()).findById(fileId);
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

        verify(fileDao, never()).findByPrescription(any(), anyInt(), anyInt());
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
    public void createStagedFileCreatesFolderAndFileAsOneUseCase() {
        final UUID folderId = UUID.randomUUID();
        final byte[] pdf = validPdf();
        final File expected = new File("report_.pdf", pdf);
        when(fileDao.createFolder()).thenReturn(folderId);
        when(fileDao.create(folderId, "report_.pdf", pdf)).thenReturn(expected);

        final File result = fileService.createStagedFile("../report\".pdf", pdf);

        assertSame(expected, result);
        final org.mockito.InOrder order = inOrder(fileDao);
        order.verify(fileDao).createFolder();
        order.verify(fileDao).create(folderId, "report_.pdf", pdf);
    }

    @Test
    public void createStagedFileRejectsExtensionContentMismatchBeforeCreatingFolder() {
        assertThrows(InvalidParameterException.class,
                () -> fileService.createStagedFile("not-really.pdf", "plain text".getBytes()));

        verify(fileDao, never()).createFolder();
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
        final byte[] oversized = new byte[FileService.MAX_UPLOAD_SIZE_BYTES + 1];

        assertThrows(InvalidParameterException.class,
                () -> fileService.createStagedFile("large.pdf", oversized));

        verify(fileDao, never()).createFolder();
    }

    @Test
    public void createStagedFileRejectsGenericZipRenamedAsDocx() {
        final byte[] genericZip = new byte[]{'P', 'K', 3, 4, 0, 0, 0, 0};

        assertThrows(InvalidParameterException.class,
                () -> fileService.createStagedFile("fake.docx", genericZip));

        verify(fileDao, never()).createFolder();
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
    public void discardStagedFilesValidatesAllFilesBeforeDeletingThem() {
        final UUID first = UUID.randomUUID();
        final UUID second = UUID.randomUUID();
        when(fileDao.isStaged(first)).thenReturn(true);
        when(fileDao.isStaged(second)).thenReturn(true);
        when(fileDao.deleteStaged(first)).thenReturn(true);
        when(fileDao.deleteStaged(second)).thenReturn(true);

        fileService.discardStagedFiles(List.of(first, second));

        final org.mockito.InOrder order = inOrder(fileDao);
        order.verify(fileDao).isStaged(first);
        order.verify(fileDao).isStaged(second);
        order.verify(fileDao).deleteStaged(first);
        order.verify(fileDao).deleteStaged(second);
    }

    @Test
    public void discardStagedFilesRejectsDuplicateIdsBeforeDeleting() {
        final UUID id = UUID.randomUUID();

        assertThrows(InvalidParameterException.class,
                () -> fileService.discardStagedFiles(List.of(id, id)));

        verify(fileDao, never()).deleteStaged(any());
    }

    @Test
    public void discardStagedFilesDoesNotDeleteAnythingWhenValidationFails() {
        final UUID valid = UUID.randomUUID();
        final UUID missing = UUID.randomUUID();
        when(fileDao.isStaged(valid)).thenReturn(true);
        when(fileDao.isStaged(missing)).thenReturn(false);

        assertThrows(FileNotFoundException.class,
                () -> fileService.discardStagedFiles(List.of(valid, missing)));

        verify(fileDao, never()).deleteStaged(any());
    }

    @Test
    public void cleanupExpiredStagingUsesTwentyFourHourCutoff() {
        when(fileDao.deleteExpiredStaging(any())).thenReturn(2);
        final LocalDateTime before = LocalDateTime.now().minusHours(24).minusSeconds(1);

        final int deleted = fileService.cleanupExpiredStaging();

        final LocalDateTime after = LocalDateTime.now().minusHours(24).plusSeconds(1);
        final ArgumentCaptor<LocalDateTime> cutoff = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(fileDao).deleteExpiredStaging(cutoff.capture());
        assertEquals(2, deleted);
        assertTrue(cutoff.getValue().isAfter(before));
        assertTrue(cutoff.getValue().isBefore(after));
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
