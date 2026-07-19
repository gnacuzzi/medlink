package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.FileDto;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.stereotype.Controller;

import javax.servlet.ServletContext;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("files")
@Controller
public class FileResource {

    private final FileService fileService;
    private final ExamService examService;
    private final PrescriptionService prescriptionService;
    private final ServletContext servletContext;

    @Context
    private UriInfo uriInfo;

    public FileResource(final FileService fileService,
                        final ExamService examService,
                        final PrescriptionService prescriptionService,
                        final ServletContext servletContext) {
        this.fileService = fileService;
        this.examService = examService;
        this.prescriptionService = prescriptionService;
        this.servletContext = servletContext;
    }

    @GET
    @Produces({VndMediaType.FILE_V1, MediaType.APPLICATION_JSON})
    public Response getFiles(@QueryParam("examId") final String examId,
                             @QueryParam("prescriptionId") final String prescriptionId,
                             @QueryParam("role") final String role,
                             @QueryParam("page") @DefaultValue("1") final int page,
                             @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        final UUID examUuid = parseUuidOrNull(examId);
        final UUID prescriptionUuid = parseUuidOrNull(prescriptionId);

        if ((examId != null && examUuid == null)
                || (prescriptionId != null && prescriptionUuid == null)
                || (examUuid != null && prescriptionUuid != null)) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final FileCollectionRole collectionRole = parseCollectionRole(role);
        if (role != null && collectionRole == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final int safePage = PaginationConstants.safePage(page);
        final int safePageSize = PaginationConstants.safePageSize(pageSize);
        final PaginatedResult<File> result;

        if (examUuid != null) {
            final Optional<Exam> examOpt = examService.findById(examUuid);
            if (!examOpt.isPresent()) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            result = paginate(extractExamFiles(examOpt.get(), collectionRole), safePage, safePageSize);
        } else if (prescriptionUuid != null) {
            if (collectionRole != null) {
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            final Optional<Prescription> prescriptionOpt = prescriptionService.findById(prescriptionUuid);
            if (!prescriptionOpt.isPresent()) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            result = paginate(safeFiles(prescriptionOpt.get().getPrescriptionFiles()), safePage, safePageSize);
        } else {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final List<FileDto> body = result.getItems().stream()
                .map(file -> FileDto.fromFile(file, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<FileDto>> entity = new GenericEntity<List<FileDto>>(body) { };

        final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                .header("X-Total-Count", result.getTotalItems());

        final String linkHeader = buildLinkHeader(result, examId, prescriptionId, role, safePageSize);
        if (!linkHeader.isBlank()) {
            responseBuilder.header("Link", linkHeader);
        }

        return responseBuilder.build();
    }

    @GET
    @Path("{id}")
    @Produces({VndMediaType.FILE_V1, MediaType.APPLICATION_JSON})
    public Response getFileMetadata(@PathParam("id") final String id) {
        final Optional<File> fileOpt = findFile(id);

        if (!fileOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(FileDto.fromFile(fileOpt.get(), uriInfo)).build();
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces({VndMediaType.FILE_V1, MediaType.APPLICATION_JSON})
    public Response createFile(@FormDataParam("file") final InputStream fileStream,
                               @FormDataParam("file") final FormDataContentDisposition fileDisposition) {
        if (fileStream == null || fileDisposition == null || fileDisposition.getFileName() == null
                || fileDisposition.getFileName().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        try {
            final byte[] bytes = IOUtils.toByteArray(fileStream);
            if (bytes.length == 0) {
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            final UUID folderId = fileService.createFolder();
            if (folderId == null) {
                throw new InvalidParameterException("Failed to create staging folder");
            }

            final File created = fileService.create(folderId, fileDisposition.getFileName().trim(), bytes);
            return Response.created(uriInfo.getBaseUriBuilder()
                            .path("files")
                            .path(created.getId().toString())
                            .build())
                    .entity(FileDto.fromFile(created, uriInfo))
                    .build();
        } catch (IOException e) {
            throw new InvalidParameterException("Invalid multipart content");
        }
    }

    @GET
    @Path("{id}/content")
    public Response getFileContent(@PathParam("id") final String id,
                                   @QueryParam("download") @DefaultValue("false") final boolean download,
                                   @Context final Request request) {
        final Optional<File> fileOpt = findFile(id);

        if (!fileOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        final File file = fileOpt.get();
        final EntityTag eTag = ApiCacheSupport.eTagOf(file.getFile());
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }

        final String contentType = detectContentType(file.getFilename());
        final String dispositionType = download ? "attachment" : "inline";

        return Response.ok(file.getFile(), contentType)
                .tag(eTag)
                .cacheControl(ApiCacheSupport.revalidate())
                .lastModified(toDate(file.getUpdatedAt()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        dispositionType + "; filename=\"" + file.getFilename() + "\"")
                .header(HttpHeaders.CONTENT_LENGTH, file.getFile().length)
                .build();
    }

    private java.util.Date toDate(final java.time.LocalDateTime value) {
        if (value == null) {
            return null;
        }
        return java.util.Date.from(value.atZone(java.time.ZoneId.systemDefault()).toInstant());
    }

    private Optional<File> findFile(final String id) {
        final UUID fileId = parseUuidOrNull(id);
        if (fileId == null) {
            return Optional.empty();
        }
        return fileService.findById(fileId);
    }

    private UUID parseUuidOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private FileCollectionRole parseCollectionRole(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            return FileCollectionRole.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private List<File> extractExamFiles(final Exam exam, final FileCollectionRole role) {
        if (role == FileCollectionRole.ORDER) {
            return safeFiles(exam.getOrderFiles());
        }
        if (role == FileCollectionRole.RESULT) {
            return safeFiles(exam.getResultFiles());
        }

        final List<File> files = new ArrayList<>();
        files.addAll(safeFiles(exam.getOrderFiles()));
        files.addAll(safeFiles(exam.getResultFiles()));
        return files;
    }

    private List<File> safeFiles(final List<File> files) {
        return files == null ? Collections.emptyList() : files;
    }

    private PaginatedResult<File> paginate(final List<File> files, final int page, final int pageSize) {
        final int totalItems = files.size();
        if (totalItems == 0) {
            return new PaginatedResult<>(Collections.emptyList(), 0, pageSize, page, 0);
        }

        final int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        if (page > totalPages) {
            return new PaginatedResult<>(Collections.emptyList(), totalItems, pageSize, page, totalPages);
        }

        final int fromIndex = (page - 1) * pageSize;
        final int toIndex = Math.min(fromIndex + pageSize, totalItems);
        return new PaginatedResult<>(files.subList(fromIndex, toIndex), totalItems, pageSize, page, totalPages);
    }

    private String buildLinkHeader(final PaginatedResult<File> result,
                                   final String examId,
                                   final String prescriptionId,
                                   final String role,
                                   final int pageSize) {
        if (result.getTotalPages() == 0) {
            return formatLink(buildCollectionUri(1, pageSize, examId, prescriptionId, role), "self");
        }

        final StringBuilder linkHeader = new StringBuilder();
        appendLink(linkHeader, buildCollectionUri(result.getCurrentPage(), pageSize, examId, prescriptionId, role), "self");
        appendLink(linkHeader, buildCollectionUri(1, pageSize, examId, prescriptionId, role), "first");

        if (result.hasPrevious()) {
            appendLink(linkHeader, buildCollectionUri(result.getPreviousPage(), pageSize, examId, prescriptionId, role), "prev");
        }

        if (result.hasNext()) {
            appendLink(linkHeader, buildCollectionUri(result.getNextPage(), pageSize, examId, prescriptionId, role), "next");
        }

        appendLink(linkHeader, buildCollectionUri(result.getTotalPages(), pageSize, examId, prescriptionId, role), "last");
        return linkHeader.toString();
    }

    private URI buildCollectionUri(final int page,
                                   final int pageSize,
                                   final String examId,
                                   final String prescriptionId,
                                   final String role) {
        final UriBuilder builder = uriInfo.getBaseUriBuilder()
                .path("files")
                .queryParam("page", page)
                .queryParam("pageSize", pageSize);

        if (examId != null && !examId.trim().isEmpty()) {
            builder.queryParam("examId", examId);
        }
        if (prescriptionId != null && !prescriptionId.trim().isEmpty()) {
            builder.queryParam("prescriptionId", prescriptionId);
        }
        if (role != null && !role.trim().isEmpty()) {
            builder.queryParam("role", role);
        }

        return builder.build();
    }

    private void appendLink(final StringBuilder builder, final URI uri, final String rel) {
        if (builder.length() > 0) {
            builder.append(", ");
        }
        builder.append(formatLink(uri, rel));
    }

    private String formatLink(final URI uri, final String rel) {
        return "<" + uri + ">; rel=\"" + rel + "\"";
    }

    private String detectContentType(final String filename) {
        String mime = servletContext.getMimeType(filename);

        if (mime == null || mime.isBlank()) {
            mime = URLConnection.guessContentTypeFromName(filename);
        }

        if (mime == null || mime.isBlank()) {
            mime = MediaType.APPLICATION_OCTET_STREAM;
        }

        return mime;
    }

    private enum FileCollectionRole {
        ORDER,
        RESULT
    }
}
