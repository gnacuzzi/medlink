package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.webapp.form.ScheduleForm;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.time.Duration;
import java.time.LocalTime;

public class ValidScheduleDurationValidator implements ConstraintValidator<ValidScheduleDuration, Object> {

    private int minMinutes;
    private int maxHours;

    @Override
    public void initialize(ValidScheduleDuration constraintAnnotation) {
        this.minMinutes = constraintAnnotation.minMinutes();
        this.maxHours = constraintAnnotation.maxHours();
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
                return true;
            }
            
            Duration duration = Duration.between(startTime, endTime);
            long durationMinutes = duration.toMinutes();
            long durationHours = duration.toHours();
            
            context.disableDefaultConstraintViolation();
            
            if (durationMinutes < minMinutes) {
                context.buildConstraintViolationWithTemplate("{validation.schedule.min.duration}")
                       .addPropertyNode("endTime")
                       .addConstraintViolation();
                return false;
            }
            
            if (durationHours > maxHours) {
                context.buildConstraintViolationWithTemplate("{validation.schedule.max.duration}")
                       .addPropertyNode("endTime")
                       .addConstraintViolation();
                return false;
            }
        }
        
        return true;
    }
}
