package ar.edu.itba.paw.services;

import org.junit.Test;

import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class ApplicationUrlBuilderTest {

    private static final String BASE_URL = "https://example.test/paw2025b-09";
    private static final UUID ID = UUID.fromString("7d5b574a-1e81-4d42-881f-8b6f75a6cdb0");

    private final ApplicationUrlBuilder urls = new ApplicationUrlBuilder(BASE_URL + "/");

    @Test
    public void buildsEveryEmailDestinationUsingCurrentSpaRoutes() {
        assertEquals(BASE_URL, urls.applicationHome());
        assertEquals(BASE_URL + "/exams/detail?id=" + ID, urls.examDetail(ID));
        assertEquals(BASE_URL + "/exams/upload?id=" + ID, urls.examUpload(ID));
        assertEquals(BASE_URL + "/appointments/detail?id=" + ID, urls.appointmentDetail(ID));
        assertEquals(BASE_URL + "/prescriptions/detail?id=" + ID, urls.prescriptionDetail(ID));
    }

    @Test
    public void passwordResetKeepsContextPathAndEncodesToken() {
        assertEquals(BASE_URL + "/reset-password?token=token+with+spaces%2Fand%3Fsymbols",
                urls.passwordReset("token with spaces/and?symbols"));
    }

    @Test
    public void rejectsAnEmptyBaseUrl() {
        assertThrows(IllegalArgumentException.class, () -> new ApplicationUrlBuilder("  "));
    }
}
