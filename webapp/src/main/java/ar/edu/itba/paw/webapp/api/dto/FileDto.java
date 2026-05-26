package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.model.File;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.net.URLConnection;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class FileDto {

    private String id;
    private String filename;
    private String contentType;
    private int sizeBytes;
    private Links links;

    public FileDto() {
    }

    public static FileDto fromFile(final File file, final UriInfo uriInfo) {
        final FileDto dto = new FileDto();

        dto.id = file.getId().toString();
        dto.filename = file.getFilename();
        dto.contentType = detectContentType(file.getFilename());
        dto.sizeBytes = file.getFile() == null ? 0 : file.getFile().length;

        final URI selfUri = uriInfo.getBaseUriBuilder().path("files").path(file.getId().toString()).build();
        final Links links = new Links();
        links.self = selfUri;
        links.content = uriInfo.getBaseUriBuilder()
                .path("files")
                .path(file.getId().toString())
                .path("content")
                .build();

        dto.links = links;
        return dto;
    }

    private static String detectContentType(final String filename) {
        final String contentType = URLConnection.guessContentTypeFromName(filename);
        return contentType == null || contentType.isBlank()
                ? "application/octet-stream"
                : contentType;
    }

    public String getId() {
        return id;
    }

    public String getFilename() {
        return filename;
    }

    public String getContentType() {
        return contentType;
    }

    public int getSizeBytes() {
        return sizeBytes;
    }

    public Links getLinks() {
        return links;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Links {
        private URI self;
        private URI content;

        public URI getSelf() {
            return self;
        }

        public URI getContent() {
            return content;
        }
    }
}
