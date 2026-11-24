package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ApiParametersTest {

    @Test
    public void parsesSupportedParameterTypesConsistently() {
        final UUID id = UUID.randomUUID();

        assertEquals(id, ApiParameters.optionalUuid(" " + id + " "));
        assertEquals(LocalDate.of(2026, 9, 27), ApiParameters.optionalDate("2026-09-27"));
        assertEquals(LocalDateTime.of(2026, 9, 27, 12, 30),
                ApiParameters.optionalDateTime("2026-09-27T12:30"));
        assertEquals(ExamStatus.PENDING_PATIENT,
                ApiParameters.optionalEnum("pending_patient", ExamStatus.class));
        assertEquals(Arrays.asList(id, id),
                ApiParameters.uuidList(Arrays.asList(id.toString(), id.toString()), "Invalid id"));
    }

    @Test
    public void optionalParametersReturnNullForBlankOrMalformedValues() {
        assertNull(ApiParameters.optionalUuid("not-a-uuid"));
        assertNull(ApiParameters.optionalDate("27/09/2026"));
        assertNull(ApiParameters.optionalDateTime("tomorrow"));
        assertNull(ApiParameters.optionalEnum("unknown", ExamStatus.class));
    }

    @Test(expected = InvalidParameterException.class)
    public void requiredUuidUsesGlobalInvalidParameterContract() {
        ApiParameters.requiredUuid("invalid", "Invalid id");
    }
}
