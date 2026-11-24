package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.webapp.form.ScheduleForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

@Component
public class NoScheduleOverlapValidator implements ConstraintValidator<NoScheduleOverlap, ScheduleForm> {

    private static final Logger LOGGER = LoggerFactory.getLogger(NoScheduleOverlapValidator.class);

    @Autowired
    private ScheduleService scheduleService;

    @Override
    public void initialize(NoScheduleOverlap constraintAnnotation) {
    }

    @Override
    public boolean isValid(ScheduleForm form, ConstraintValidatorContext context) {
        if (form == null || form.getWeekdays() == null || form.getWeekdays().isEmpty()) {
            return true; // Let other validators handle null/empty cases
        }

        if (form.getMedicId() == null) {
            return true; // Can't validate without medicId
        }

        if (form.getStartTime() == null || form.getEndTime() == null) {
            return true; // Let other validators handle null times
        }

        LOGGER.debug("Validating schedule overlap for medic {} with {} weekdays", 
                form.getMedicId(), form.getWeekdays().size());

        try {
            return !scheduleService.hasScheduleOverlaps(form.getMedicId(), form.getWeekdays(), 
                    form.getStartTime(), form.getEndTime());
        } catch (Exception e) {
            LOGGER.error("Error validating schedule overlap for medic {}", form.getMedicId(), e);
            return true; // Default to valid on error
        }
    }
}
