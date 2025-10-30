package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.webapp.form.ScheduleForm;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.time.LocalTime;

public class ValidBusinessHoursValidator implements ConstraintValidator<ValidBusinessHours, Object> {

    private int earliestHour;
    private int latestHour;

    @Override
    public void initialize(ValidBusinessHours constraintAnnotation) {
        this.earliestHour = constraintAnnotation.earliestHour();
        this.latestHour = constraintAnnotation.latestHour();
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
            
            context.disableDefaultConstraintViolation();
            boolean isValid = true;
            
            if (startTime.getHour() < earliestHour) {
                context.buildConstraintViolationWithTemplate("{validation.schedule.time.range}")
                       .addPropertyNode("startTime")
                       .addConstraintViolation();
                isValid = false;
            }
            
            if (endTime.getHour() > latestHour || (endTime.getHour() == latestHour && endTime.getMinute() > 0)) {
                context.buildConstraintViolationWithTemplate("{validation.schedule.time.range}")
                       .addPropertyNode("endTime")
                       .addConstraintViolation();
                isValid = false;
            }
            
            return isValid;
        }
        
        return true;
    }
}
