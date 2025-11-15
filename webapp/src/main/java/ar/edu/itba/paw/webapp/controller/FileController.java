package ar.edu.itba.paw.webapp.controller;

import java.net.URLConnection;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.File;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/files")
public class FileController {

    private final static Logger LOGGER = LoggerFactory.getLogger(FileController.class);
    private final FileService fileService;

    @Autowired
    private ServletContext servletContext;

    @Autowired
    public FileController(final FileService fileService) {
        this.fileService = fileService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getFileById(@PathVariable final UUID id, 
                                              HttpServletRequest request) {
        final Optional<File> fileOpt = fileService.findById(id);

        if (!fileOpt.isPresent()) {
            LOGGER.warn("File not found for id: {}", id);
            return ResponseEntity.notFound().build();
        }

        final File file = fileOpt.get();

        String download = request.getParameter("download");
        boolean forceDownload = "true".equals(download);

        LOGGER.info("Requested file: {}, forceDownload: {}", file.getFilename(), forceDownload);

        HttpHeaders headers = new HttpHeaders();
        
        if (forceDownload) {
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", file.getFilename());
            headers.setContentLength(file.getFile().length);
            LOGGER.info("Forcing download for file: {}", file.getFilename());
            return new ResponseEntity<>(file.getFile(), headers, HttpStatus.OK);
        } else {
            String mime = Optional.ofNullable(servletContext.getMimeType(file.getFilename()))
                    .orElseGet(() -> URLConnection.guessContentTypeFromName(file.getFilename()));
            if (mime == null || mime.isBlank()) {
                mime = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
            
            LOGGER.info("Determined MIME type: {}", mime);

            //Para mejorar la forma en la que se ven las imagenes para el usuario
            //todo: ver si se puede mejorar esto
            if (mime.startsWith("image/")) {
                String base64Image = java.util.Base64.getEncoder().encodeToString(file.getFile());
                String htmlContent = String.format(
                    "<!DOCTYPE html>" +
                    "<html><head>" +
                    "<meta charset='UTF-8'>" +
                    "<title>%s</title>" +
                    "<style>" +
                    "body { margin: 0; padding: 20px; background: #f8f9fa; display: flex; align-items: center; justify-content: center; min-height: calc(100vh - 40px); }" +
                    "img { max-width: 100%%; max-height: 100%%; object-fit: contain; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); }" +
                    "</style>" +
                    "</head><body>" +
                    "<img src='data:%s;base64,%s' alt='%s' />" +
                    "</body></html>",
                    file.getFilename(), mime, base64Image, file.getFilename()
                );
                
                headers.setContentType(MediaType.TEXT_HTML);
                headers.set(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"");
                LOGGER.info("Serving image file inline: {}", file.getFilename());
                return new ResponseEntity<>(htmlContent.getBytes(), headers, HttpStatus.OK);
            } else {
                headers.set(HttpHeaders.CONTENT_TYPE, mime);
                headers.set(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"");
                headers.setContentLength(file.getFile().length);
                LOGGER.info("Serving file inline: {} with MIME type: {}", file.getFilename(), mime);
                return new ResponseEntity<>(file.getFile(), headers, HttpStatus.OK);
            }
        }
    }

}
