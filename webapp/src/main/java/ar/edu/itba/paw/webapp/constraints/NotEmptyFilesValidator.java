package ar.edu.itba.paw.webapp.constraints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.List;

public class NotEmptyFilesValidator implements ConstraintValidator<NotEmptyFiles, List<MultipartFile>> {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotEmptyFilesValidator.class);

    @Override
    public void initialize(NotEmptyFiles constraintAnnotation) {
    }

    @Override
    public boolean isValid(List<MultipartFile> files, ConstraintValidatorContext context) {
        if (files == null) {
            LOGGER.debug("File list is null");
            return false;
        }

        boolean hasValidFile = files.stream()
                .anyMatch(file -> file != null && !file.isEmpty());

        if (!hasValidFile) {
            LOGGER.debug("No valid files found in the list");
        }

        return hasValidFile;
    }
}
