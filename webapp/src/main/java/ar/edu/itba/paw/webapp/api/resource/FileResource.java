package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.FileCollectionRole;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.FileUploadPolicy;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.FileDto;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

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
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("files")
@Controller
public class FileResource {

    private final FileService fileService;

    @Context
    private UriInfo uriInfo;

    public FileResource(final FileService fileService) {
        this.fileService = fileService;
    }

    @GET
    @Produces({VndMediaType.FILE_V1, MediaType.APPLICATION_JSON})
    public Response getFiles(@QueryParam("examId") final String examId,
                             @QueryParam("prescriptionId") final String prescriptionId,
                             @QueryParam("role") final String role,
                             @QueryParam("page") @DefaultValue("1") final int page,
                             @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        final int safePageSize = PaginationConstants.safePageSize(pageSize);
        final PaginatedResult<File> result = findRequestedFiles(
                examId, prescriptionId, role, PaginationConstants.safePage(page), safePageSize);
        if (result == null) {
            return ApiProblemResponses.response(400, "Invalid file filters.", uriInfo);
        }
        return fileCollectionResponse(result, examId, prescriptionId, role, safePageSize);
    }

    private PaginatedResult<File> findRequestedFiles(final String examId,
                                                     final String prescriptionId,
                                                     final String role,
                                                     final int page,
                                                     final int pageSize) {
        final UUID examUuid = parseUuidOrNull(examId);
        final UUID prescriptionUuid = parseUuidOrNull(prescriptionId);

        if ((examId != null && examUuid == null)
                || (prescriptionId != null && prescriptionUuid == null)
                || (examUuid != null && prescriptionUuid != null)) {
            return null;
        }

        final FileCollectionRole collectionRole = parseCollectionRole(role);
        if ((role != null && collectionRole == null)
                || (examUuid == null && prescriptionUuid == null)
                || (prescriptionUuid != null && collectionRole != null)) {
            return null;
        }

        final AuthenticatedActor actor = currentActor();
        if (examUuid != null) {
            return fileService.findByExam(examUuid, collectionRole, page, pageSize, actor);
        }
        return fileService.findByPrescription(prescriptionUuid, page, pageSize, actor);
    }

    private Response fileCollectionResponse(final PaginatedResult<File> result,
                                            final String examId,
                                            final String prescriptionId,
                                            final String role,
                                            final int pageSize) {
        final List<FileDto> body = result.getItems().stream()
                .map(file -> FileDto.fromFile(file, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<FileDto>> entity = new GenericEntity<List<FileDto>>(body) { };

        final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                .header("X-Total-Count", result.getTotalItems());

        final String linkHeader = buildLinkHeader(result, examId, prescriptionId, role, pageSize);
        if (!linkHeader.isBlank()) {
            responseBuilder.header("Link", linkHeader);
        }

        return responseBuilder.build();
    }

    @GET
    @Path("{id}")
    @Produces({VndMediaType.FILE_V1, MediaType.APPLICATION_JSON})
    public Response getFileMetadata(@PathParam("id") final String id) {
        final Optional<File> fileOpt = findFile(id, currentActor());

        if (!fileOpt.isPresent()) {
            return ApiProblemResponses.response(404, "File not found.", uriInfo);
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
            return ApiProblemResponses.response(400, "A non-empty file is required.", uriInfo);
        }

        try {
            final byte[] bytes = fileStream.readNBytes(FileService.MAX_UPLOAD_SIZE_BYTES + 1);
            if (bytes.length == 0) {
                return ApiProblemResponses.response(400, "A non-empty file is required.", uriInfo);
            }
            if (bytes.length > FileService.MAX_UPLOAD_SIZE_BYTES) {
                throw new InvalidParameterException("File exceeds the 5 MB size limit");
            }

            final File created = fileService.createStagedFile(fileDisposition.getFileName(), bytes);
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
        final Optional<File> fileOpt = findFile(id, currentActor());

        if (!fileOpt.isPresent()) {
            return ApiProblemResponses.response(404, "File not found.", uriInfo);
        }

        final File file = fileOpt.get();
        final EntityTag eTag = ApiCacheSupport.eTagOf(file.getFile());
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }

        final String contentType = FileUploadPolicy.contentType(file.getFilename(), file.getFile());
        final String dispositionType = download ? "attachment" : "inline";

        return Response.ok(file.getFile(), contentType)
                .tag(eTag)
                .cacheControl(ApiCacheSupport.revalidate())
                .lastModified(toDate(file.getUpdatedAt()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition(dispositionType, file.getFilename()))
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CONTENT_LENGTH, file.getFile().length)
                .build();
    }

    private java.util.Date toDate(final java.time.LocalDateTime value) {
        if (value == null) {
            return null;
        }
        return java.util.Date.from(value.atZone(java.time.ZoneId.systemDefault()).toInstant());
    }

    private Optional<File> findFile(final String id, final AuthenticatedActor actor) {
        final UUID fileId = parseUuidOrNull(id);
        if (fileId == null) {
            return Optional.empty();
        }
        return fileService.findById(fileId, actor);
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

    private AuthenticatedActor currentActor() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new ForbiddenOperationException();
        }

        final PawUserDetails principal = (PawUserDetails) authentication.getPrincipal();
        if (principal.isMedic()) {
            return new AuthenticatedActor(principal.getRoleId(), AuthenticatedActor.Role.MEDIC);
        }
        if (principal.isPatient()) {
            return new AuthenticatedActor(principal.getRoleId(), AuthenticatedActor.Role.PATIENT);
        }
        throw new ForbiddenOperationException();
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

    private String contentDisposition(final String dispositionType, final String filename) {
        final String safeName = FileUploadPolicy.sanitizeFilename(filename);
        final String asciiFallback = safeName.replaceAll("[^\\x20-\\x7E]", "_")
                .replace('"', '_')
                .replace('\\', '_');
        final String encoded = URLEncoder.encode(safeName, StandardCharsets.UTF_8).replace("+", "%20");
        return dispositionType + "; filename=\"" + asciiFallback + "\"; filename*=UTF-8''" + encoded;
    }

}
