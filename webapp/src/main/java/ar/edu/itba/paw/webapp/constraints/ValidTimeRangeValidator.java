package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.webapp.form.ScheduleForm;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.time.LocalTime;

public class ValidTimeRangeValidator implements ConstraintValidator<ValidTimeRange, Object> {

    @Override
    public void initialize(ValidTimeRange constraintAnnotation) {
    }

    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context) {
        if (obj == null) {
            return true;
        }
        
        if (obj instanceof ScheduleForm) {
            ScheduleForm form = (ScheduleForm) obj;
            LocalTime startTime = form.getStartTime();
            LocalTime endTime = form.getEndTime();
            
            if (startTime == null || endTime == null) {
                return true;
            }
            
            if (!endTime.isAfter(startTime)) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("{validation.timeRange.invalid}")
                       .addPropertyNode("endTime")
                       .addConstraintViolation();
                return false;
            }
        }
        
        return true;
    }
}
