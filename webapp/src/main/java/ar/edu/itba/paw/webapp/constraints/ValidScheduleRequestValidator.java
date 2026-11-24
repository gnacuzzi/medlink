package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.webapp.api.dto.ScheduleRequestData;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.UUID;

public class ValidScheduleRequestValidator implements ConstraintValidator<ValidScheduleRequest, ScheduleRequestData> {

    @Override
    public boolean isValid(final ScheduleRequestData dto, final ConstraintValidatorContext context) {
        if (dto == null) {
            return true;
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        if (hasText(dto.scheduleMedicId()) && !isUuid(dto.scheduleMedicId())) {
            addViolation(context, "{validation.schedule.medic.invalid}", "medicId");
            valid = false;
        }

        if (dto.scheduleWeekdays() != null) {
            for (String weekday : dto.scheduleWeekdays()) {
                if (!isWeekday(weekday)) {
                    addViolation(context, "{validation.schedule.weekday.invalid}", dto.scheduleWeekdaysField());
                    valid = false;
                    break;
                }
            }
        }

        final LocalTime startTime = parseTime(dto.scheduleStartTime());
        final LocalTime endTime = parseTime(dto.scheduleEndTime());
        if (hasText(dto.scheduleStartTime()) && startTime == null) {
            addViolation(context, "{validation.schedule.startTime.invalid}", "startTime");
            valid = false;
        }
        if (hasText(dto.scheduleEndTime()) && endTime == null) {
            addViolation(context, "{validation.schedule.endTime.invalid}", "endTime");
            valid = false;
        }
        if (startTime == null || endTime == null) {
            return valid;
        }

        if (!endTime.isAfter(startTime)) {
            addViolation(context, "{validation.timeRange.invalid}", "endTime");
            return false;
        }
        if (startTime.isBefore(LocalTime.of(6, 0))) {
            addViolation(context, "{validation.schedule.time.range}", "startTime");
            valid = false;
        }
        if (endTime.isAfter(LocalTime.of(22, 0))) {
            addViolation(context, "{validation.schedule.time.range}", "endTime");
            valid = false;
        }

        final Duration duration = Duration.between(startTime, endTime);
        if (duration.compareTo(Duration.ofMinutes(30)) < 0) {
            addViolation(context, "{validation.schedule.min.duration}", "endTime");
            valid = false;
        } else if (duration.compareTo(Duration.ofHours(12)) > 0) {
            addViolation(context, "{validation.schedule.max.duration}", "endTime");
            valid = false;
        }
        return valid;
    }

    private void addViolation(final ConstraintValidatorContext context,
                              final String message,
                              final String field) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }

    private boolean hasText(final String value) {
        return value != null && !value.trim().isEmpty();
    }

    private boolean isUuid(final String value) {
        try {
            UUID.fromString(value.trim());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean isWeekday(final String value) {
        if (!hasText(value)) {
            return false;
        }
        try {
            DayOfWeek.valueOf(value.trim().toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private LocalTime parseTime(final String value) {
        if (!hasText(value)) {
            return null;
        }
        try {
            return LocalTime.parse(value.trim());
        } catch (RuntimeException e) {
            return null;
        }
    }
}
