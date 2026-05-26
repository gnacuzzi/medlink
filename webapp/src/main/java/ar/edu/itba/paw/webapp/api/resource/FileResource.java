package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.webapp.api.dto.FileDto;
import org.springframework.stereotype.Controller;

import javax.servlet.ServletContext;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URLConnection;
import java.util.Optional;
import java.util.UUID;

@Path("files")
@Controller
public class FileResource {

    private final FileService fileService;
    private final ServletContext servletContext;

    @Context
    private UriInfo uriInfo;

    public FileResource(final FileService fileService, final ServletContext servletContext) {
        this.fileService = fileService;
        this.servletContext = servletContext;
    }

    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getFileMetadata(@PathParam("id") final String id) {
        final Optional<File> fileOpt = findFile(id);

        if (!fileOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(FileDto.fromFile(fileOpt.get(), uriInfo)).build();
    }

    @GET
    @Path("{id}/content")
    public Response getFileContent(@PathParam("id") final String id,
                                   @QueryParam("download") @DefaultValue("false") final boolean download) {
        final Optional<File> fileOpt = findFile(id);

        if (!fileOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        final File file = fileOpt.get();
        final String contentType = detectContentType(file.getFilename());
        final String dispositionType = download ? "attachment" : "inline";

        return Response.ok(file.getFile(), contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        dispositionType + "; filename=\"" + file.getFilename() + "\"")
                .header(HttpHeaders.CONTENT_LENGTH, file.getFile().length)
                .build();
    }

    private Optional<File> findFile(final String id) {
        final UUID fileId;

        try {
            fileId = UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }

        return fileService.findById(fileId);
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
}
