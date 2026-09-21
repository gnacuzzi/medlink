package ar.edu.itba.paw.webapp.api.dto;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CreateScheduleDtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeClass
    public static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterClass
    public static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    public void validRequestHasNoViolations() {
        // 1. Precondiciones
        final CreateScheduleDto dto = dto(
                UUID.randomUUID().toString(), List.of("MONDAY"), "09:00", "10:00");

        // 2. Una única invocación al objeto bajo prueba
        final Set<ConstraintViolation<CreateScheduleDto>> violations = validator.validate(dto);

        // 3. Postcondiciones
        assertTrue(violations.isEmpty());
    }

    @Test
    public void invalidRequestReportsAllFieldsTogether() {
        // 1. Precondiciones
        final CreateScheduleDto dto = dto("invalid", List.of("NOT_A_DAY"), "bad-start", "bad-end");

        // 2. Una única invocación al objeto bajo prueba
        final Set<ConstraintViolation<CreateScheduleDto>> violations = validator.validate(dto);

        // 3. Postcondiciones
        final Set<String> fields = violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
        assertEquals(Set.of("medicId", "weekday", "startTime", "endTime"), fields);
    }

    @Test
    public void invalidBatchRequestReportsAllFieldsTogether() {
        // 1. Precondiciones
        final CreateSchedulesDto dto = new CreateSchedulesDto();
        dto.setMedicId("invalid");
        dto.setWeekdays(List.of("NOT_A_DAY"));
        dto.setStartTime("bad-start");
        dto.setEndTime("bad-end");

        // 2. Una única invocación al objeto bajo prueba
        final Set<ConstraintViolation<CreateSchedulesDto>> violations = validator.validate(dto);

        // 3. Postcondiciones
        final Set<String> fields = violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
        assertEquals(Set.of("medicId", "weekdays", "startTime", "endTime"), fields);
    }

    private CreateScheduleDto dto(final String medicId,
                                  final List<String> weekdays,
                                  final String startTime,
                                  final String endTime) {
        final CreateScheduleDto dto = new CreateScheduleDto();
        dto.setMedicId(medicId);
        dto.setWeekday(weekdays.get(0));
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
        return dto;
    }
}
