package ar.edu.itba.paw.webapp.controller;

import javax.servlet.http.HttpServletRequest;


import ar.edu.itba.paw.model.exceptions.*;

import org.apache.commons.fileupload.FileUploadBase;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.io.IOException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ UserNotFoundException.class, MedicNotFoundException.class,
            PatientNotFoundException.class, ExamNotFoundException.class,
            FileNotFoundException.class, PageNotFoundException.class,
            AppointmentNotFoundException.class })
    public ModelAndView handleEntityNotFound(GenericRuntimeException ex, HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("path", req.getRequestURI());
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler({ DuplicateEntityException.class, InvalidParameterException.class, 
            InvalidTokenException.class, DataInconsistencyException.class,
            IOException.class})
    public ModelAndView handleBadRequest(GenericRuntimeException ex, HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("path", req.getRequestURI());
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler({ TypeMismatchException.class, MethodArgumentTypeMismatchException.class })
    public ModelAndView handleTypeMismatch(HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("path", req.getRequestURI());
        mav.addObject("message", "Invalid parameter format in the URL.");
        return mav;
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView notFound(final Exception e) {
        return new ModelAndView("error/404");
    }

    @ExceptionHandler({ MaxUploadSizeExceededException.class, MultipartException.class })
    public ModelAndView handleUploadTooLarge(Exception ex, HttpServletRequest req) {
        final String uri = req.getRequestURI();

        // Extraer IDs de la URL para determinar el forward
        String forwardPath = null;
        
        if (uri.contains("/exams/create/")) {
            // Extraer patientId de la URL "/exams/create/{patientId}"
            String patientIdStr = uri.substring(uri.lastIndexOf('/') + 1);
            forwardPath = "forward:/exams/create/" + patientIdStr;
        } else if (uri.contains("/exams/upload-result/")) {
            // Extraer examId de la URL "/exams/upload-result/{examId}"
            String examIdStr = uri.substring(uri.lastIndexOf('/') + 1);
            forwardPath = "forward:/exams/upload-result/" + examIdStr;
        }

        if (forwardPath == null) {
            // Fallback para otros casos
            ModelAndView mav = new ModelAndView("error/500");
            mav.addObject("path", uri);
            mav.addObject("globalUploadError", "Error en la subida de archivos");
            return mav;
        }

        // Los forms se conservan automáticamente por @SessionAttributes cuando usamos forward

        // Generar mensajes de error amigables
        FileUploadBase.FileSizeLimitExceededException perFile =
            unwrap(ex, FileUploadBase.FileSizeLimitExceededException.class);
        FileUploadBase.SizeLimitExceededException total =
            unwrap(ex, FileUploadBase.SizeLimitExceededException.class);

        java.util.List<String> fileErrors = new java.util.ArrayList<>();
        String globalUploadError = null;

        if (perFile != null) {
            String offending = perFile.getFileName();
            double limitMB = perFile.getPermittedSize() / (1024.0 * 1024.0);
            fileErrors.add(String.format("El archivo '%s' supera el límite de %.1f MB",
                offending != null ? offending : "(desconocido)", limitMB));
        } else if (total != null) {
            double limitMB = total.getPermittedSize() / (1024.0 * 1024.0);
            globalUploadError = String.format("El total de archivos supera el límite de %.1f MB", limitMB);
        } else {
            globalUploadError = "No se pudo procesar los archivos. Verificá tamaño y formato.";
        }

        // Agregar los errores a los atributos de request para que se pasen al forward
        if (!fileErrors.isEmpty()) {
            req.setAttribute("fileErrors", fileErrors);
        }
        if (globalUploadError != null) {
            req.setAttribute("globalUploadError", globalUploadError);
        }

        // Forward al GET correspondiente que re-armará el modelo completo
        ModelAndView mav = new ModelAndView(forwardPath);
        return mav;
    }

      private static <T> T unwrap(Throwable t, Class<T> type) {
          while (t != null) {
              if (type.isInstance(t)) return type.cast(t);
              t = t.getCause();
          }
          return null;
      }

    @RequestMapping("/403")
    public ModelAndView forbidden() {
        return new ModelAndView("error/403");
    }

}
