package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.FileCollectionRole;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import ar.edu.itba.paw.webapp.api.dto.FileDto;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.actorIs;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class FileResourceTest {

    private static final UUID PATIENT_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID EXAM_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");

    @Mock
    private FileService fileService;
    @Mock
    private UriInfo uriInfo;
    @Mock
    private Request request;

    private FileResource resource;

    @Before
    public void setUp() throws Exception {
        resource = new FileResource(fileService);
        final Field uriInfoField = FileResource.class.getDeclaredField("uriInfo");
        uriInfoField.setAccessible(true);
        uriInfoField.set(resource, uriInfo);
        when(uriInfo.getBaseUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri("http://localhost/api/"));
        lenient().when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/files"));

        final PawUserDetails principal = new PawUserDetails(
                PATIENT_ID,
                "patient@example.com",
                "",
                List.of(new SimpleGrantedAuthority("ROLE_PATIENT"))
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void getExamFilesReturnsRequestedPageAndPaginationHeaders() {
        final File file = storedFile("report.pdf", "%PDF-1.7".getBytes());
        when(fileService.findByExam(eq(EXAM_ID), eq(FileCollectionRole.ORDER), eq(2), eq(10), actorIs(PATIENT_ID, AuthenticatedActor.Role.PATIENT)))
                .thenReturn(new PaginatedResult<>(List.of(file), 11, 10, 2, 2));

        final Response response = resource.getFiles(EXAM_ID.toString(), null, "order", 2, 10);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals("11", response.getHeaderString("X-Total-Count"));
        assertTrue(response.getHeaderString("Link").contains("rel=\"prev\""));
        final List<?> files = (List<?>) response.getEntity();
        assertEquals(1, files.size());
        assertEquals(file.getId().toString(), ((FileDto) files.get(0)).getId());
    }

    @Test
    public void getFilesReturnsPrescriptionCollectionWithoutExamRole() {
        final UUID prescriptionId = UUID.randomUUID();
        final File file = storedFile("prescription.pdf", validPdf());
        when(fileService.findByPrescription(eq(prescriptionId), eq(1), eq(10),
                actorIs(PATIENT_ID, AuthenticatedActor.Role.PATIENT)))
                .thenReturn(new PaginatedResult<>(List.of(file), 1, 10, 1, 1));

        final Response response = resource.getFiles(null, prescriptionId.toString(), null, 1, 10);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals("1", response.getHeaderString("X-Total-Count"));
        final List<?> files = (List<?>) response.getEntity();
        assertEquals(1, files.size());
        assertEquals(file.getId().toString(), ((FileDto) files.get(0)).getId());
    }

    @Test
    public void getFilesRejectsExamRoleOnPrescriptionCollection() {
        final Response response = resource.getFiles(null, UUID.randomUUID().toString(), "order", 1, 10);

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
    }

    @Test
    public void createFileReturnsLocationAndStoresUploadedBytes() {
        final byte[] pdf = validPdf();
        final FormDataContentDisposition disposition = mock(FormDataContentDisposition.class);
        when(disposition.getFileName()).thenReturn("report.pdf");
        final Map<UUID, File> staging = givenStaging();

        final Response response = resource.createFile(new ByteArrayInputStream(pdf), disposition);

        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        assertEquals(1, staging.size());
        final File created = staging.values().iterator().next();
        assertNotNull(created);
        assertEquals("http://localhost/api/files/" + created.getId(), response.getLocation().toString());
        final FileDto body = (FileDto) response.getEntity();
        assertEquals(created.getId().toString(), body.getId());
        assertEquals("report.pdf", body.getFilename());
        assertArrayEquals(pdf, created.getFile());
    }

    @Test
    public void createFileRejectsOversizedStreamWithoutCreatingStagingData() {
        final Map<UUID, File> staging = givenStaging();
        final byte[] oversized = new byte[FileService.MAX_UPLOAD_SIZE_BYTES + 1];
        final FormDataContentDisposition disposition = mock(FormDataContentDisposition.class);
        when(disposition.getFileName()).thenReturn("large.pdf");

        assertThrows(InvalidParameterException.class,
                () -> resource.createFile(new ByteArrayInputStream(oversized), disposition));

        assertTrue(staging.isEmpty());
    }

    @Test
    public void createFileRejectsMissingMultipartPart() {
        final Map<UUID, File> staging = givenStaging();
        final Response response = resource.createFile(null, null);

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        assertTrue(staging.isEmpty());
    }

    @Test
    public void createFileRejectsInterruptedMultipartWithoutCreatingStagingData() {
        final Map<UUID, File> staging = givenStaging();
        final FormDataContentDisposition disposition = mock(FormDataContentDisposition.class);
        when(disposition.getFileName()).thenReturn("partial.pdf");
        final InputStream interrupted = new InputStream() {
            private boolean first = true;

            @Override
            public int read() throws IOException {
                if (first) {
                    first = false;
                    return '%';
                }
                throw new IOException("interrupted upload");
            }
        };

        assertThrows(InvalidParameterException.class,
                () -> resource.createFile(interrupted, disposition));
        assertTrue(staging.isEmpty());
    }

    @Test
    public void getFileContentUsesSafeDispositionAndVerifiedContentType() {
        final File file = storedFile("résumé\r\n\".pdf", validPdf());
        when(fileService.findById(eq(file.getId()), any())).thenReturn(java.util.Optional.of(file));

        final Response response = resource.getFileContent(file.getId().toString(), true, request);

        assertEquals("application/pdf", response.getMediaType().toString());
        assertEquals("nosniff", response.getHeaderString("X-Content-Type-Options"));
        final String disposition = response.getHeaderString("Content-Disposition");
        assertTrue(disposition.startsWith("attachment; filename=\""));
        assertTrue(disposition.contains("filename*=UTF-8''"));
        assertFalse(disposition.contains("\r"));
        assertFalse(disposition.contains("\n"));
    }

    private Map<UUID, File> givenStaging() {
        final Map<UUID, File> staging = new HashMap<>();
        lenient().when(fileService.createFolder()).thenAnswer(invocation -> {
            UUID folder = UUID.randomUUID();
            staging.put(folder, null);
            return folder;
        });
        lenient().when(fileService.createStagedFile(anyString(), any(byte[].class))).thenAnswer(invocation -> {
            File file = storedFile(invocation.getArgument(0), invocation.getArgument(1));
            staging.put(file.getFolderId(), file);
            return file;
        });
        return staging;
    }

    private File storedFile(final String filename, final byte[] bytes) {
        return new File(UUID.randomUUID(), UUID.randomUUID(), filename, bytes, null, null);
    }

    private byte[] validPdf() {
        return "%PDF-1.7\ncontent\n%%EOF".getBytes();
    }
}
