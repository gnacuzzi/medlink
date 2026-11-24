package ar.edu.itba.paw.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
public class ApplicationUrlBuilder {

    private final String baseUrl;

    public ApplicationUrlBuilder(@Value("${app.base.url}") final String baseUrl) {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("app.base.url must not be empty");
        }
        this.baseUrl = stripTrailingSlashes(baseUrl.trim());
    }

    public String applicationHome() {
        return baseUrl;
    }

    public String examDetail(final UUID examId) {
        return withId("/exams/detail", examId);
    }

    public String examUpload(final UUID examId) {
        return withId("/exams/upload", examId);
    }

    public String appointmentDetail(final UUID appointmentId) {
        return withId("/appointments/detail", appointmentId);
    }

    public String prescriptionDetail(final UUID prescriptionId) {
        return withId("/prescriptions/detail", prescriptionId);
    }

    public String passwordReset(final String token) {
        return baseUrl + "/reset-password?token="
                + URLEncoder.encode(token, StandardCharsets.UTF_8);
    }

    private String withId(final String path, final UUID id) {
        return baseUrl + path + "?id=" + id;
    }

    private static String stripTrailingSlashes(final String value) {
        int end = value.length();
        while (end > 0 && value.charAt(end - 1) == '/') {
            end--;
        }
        if (end == 0) {
            throw new IllegalArgumentException("app.base.url must include a host");
        }
        return value.substring(0, end);
    }
}
