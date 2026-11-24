package ar.edu.itba.paw.services;

import org.junit.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring4.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class EmailTemplateHeaderTest {

    private static final List<String> ACTIVE_TEMPLATES = Arrays.asList(
            "appointmentCreatedMedicEmailTemplate.html",
            "appointmentCreatedPatientEmailTemplate.html",
            "examCommentAddedEmailTemplate.html",
            "examRequestEmailTemplate.html",
            "examUploadedEmailTemplate.html",
            "passwordResetEmailTemplate.html",
            "prescriptionRequestEmailTemplate.html",
            "welcomeMedicEmailTemplate.html",
            "welcomePatientEmailTemplate.html"
    );

    @Test
    public void everyActiveEmailTemplateUsesTheSharedHeader() throws IOException {
        for (String template : ACTIVE_TEMPLATES) {
            String html = readResource("templates/mail/" + template);

            assertTrue(template + " must use the shared email header",
                    html.contains("mail/fragments/header :: header("));
        }
    }

    @Test
    public void sharedHeaderRendersBrandLogoLinkAndLocalizedContext() {
        SpringTemplateEngine engine = templateEngine();

        Context context = new Context(new Locale("es"));
        context.setVariable("appUrl", "https://example.test/paw-2025b-09");
        context.setVariable("subtitle", "Notificación de prueba");

        String html = engine.process("mail/fragments/header", context);

        assertTrue(html.contains("href=\"https://example.test/paw-2025b-09\""));
        assertTrue(html.contains("MedLink"));
        assertTrue(!html.contains("<img"));
        assertTrue(html.contains("Notificación de prueba"));
    }

    @Test
    public void everyActiveEmailTemplateRendersTheCompleteHeader() {
        SpringTemplateEngine engine = templateEngine();

        for (String template : ACTIVE_TEMPLATES) {
            String html = engine.process("mail/" + template.replace(".html", ""), templateContext());

            assertTrue(template + " must render the application link",
                    html.contains("href=\"https://example.test/paw-2025b-09\""));
            assertTrue(template + " must render the application name", html.contains("MedLink"));
            assertTrue(template + " must not depend on remote header images", !html.contains("<img"));
        }
    }

    @Test
    public void everyEmailCallToActionRendersItsProvidedSpaDestination() {
        SpringTemplateEngine engine = templateEngine();
        Context context = templateContext();

        Map<String, String> destinationsByTemplate = new HashMap<>();
        destinationsByTemplate.put("appointmentCreatedMedicEmailTemplate", "https://example.test/appointment");
        destinationsByTemplate.put("appointmentCreatedPatientEmailTemplate", "https://example.test/appointment");
        destinationsByTemplate.put("examCommentAddedEmailTemplate", "https://example.test/exam");
        destinationsByTemplate.put("examRequestEmailTemplate", "https://example.test/exam");
        destinationsByTemplate.put("examUploadedEmailTemplate", "https://example.test/exam");
        destinationsByTemplate.put("passwordResetEmailTemplate", "https://example.test/reset-password?token=test");
        destinationsByTemplate.put("prescriptionRequestEmailTemplate", "https://example.test/prescription");

        for (Map.Entry<String, String> entry : destinationsByTemplate.entrySet()) {
            String html = engine.process("mail/" + entry.getKey(), context);
            assertTrue(entry.getKey() + " must render its CTA destination",
                    html.contains("href=\"" + entry.getValue() + "\""));
        }
    }

    @Test
    public void emailTemplatesEscapeUserControlledText() {
        SpringTemplateEngine engine = templateEngine();
        Context context = templateContext();
        @SuppressWarnings("unchecked")
        Map<String, Object> appointment = (Map<String, Object>) context.getVariable("appointment");
        appointment.put("reason", "<script>alert('appointment')</script>");

        String appointmentHtml = engine.process("mail/appointmentCreatedPatientEmailTemplate", context);

        assertTrue(appointmentHtml.contains("&lt;script&gt;"));
        assertTrue(appointmentHtml.contains("appointment"));
        assertTrue(!appointmentHtml.contains("<script>alert('appointment')</script>"));

        @SuppressWarnings("unchecked")
        Map<String, Object> exam = (Map<String, Object>) context.getVariable("exam");
        exam.put("observations", "<img src=x onerror=alert('exam')>");

        String examHtml = engine.process("mail/examCommentAddedEmailTemplate", context);

        assertTrue(examHtml.contains("&lt;img src=x onerror=alert"));
        assertTrue(examHtml.contains("exam"));
        assertTrue(!examHtml.contains("<img src=x onerror=alert('exam')>"));
    }

    private SpringTemplateEngine templateEngine() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding(StandardCharsets.UTF_8.name());

        ResourceBundleMessageSource messages = new ResourceBundleMessageSource();
        messages.setBasename("i18n/email_messages");
        messages.setDefaultEncoding(StandardCharsets.UTF_8.name());

        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        engine.setTemplateEngineMessageSource(messages);
        return engine;
    }

    private Context templateContext() {
        Map<String, Object> patient = new HashMap<>();
        patient.put("firstName", "Pat");
        patient.put("lastName", "Ient");

        Map<String, Object> medic = new HashMap<>();
        medic.put("firstName", "Doc");
        medic.put("lastName", "Tor");
        medic.put("specialty", "Clinic");

        Map<String, Object> exam = new HashMap<>();
        exam.put("patient", patient);
        exam.put("requestingDoctor", medic);
        exam.put("studyType", "Study");
        exam.put("requestDate", new Date());
        exam.put("uploadedAt", new Date());
        exam.put("commentDate", new Date());
        exam.put("observations", "Observation");
        exam.put("patientNote", "Note");
        exam.put("status", "READY");
        exam.put("actionUrl", "https://example.test/exam");

        Map<String, Object> appointment = new HashMap<>();
        appointment.put("patient", patient);
        appointment.put("medic", medic);
        appointment.put("appointmentAt", new Date());
        appointment.put("duration", 30);
        appointment.put("reason", "Checkup");
        appointment.put("actionUrl", "https://example.test/appointment");

        Map<String, Object> prescription = new HashMap<>();
        prescription.put("requestingDoctor", medic);
        prescription.put("actionUrl", "https://example.test/prescription");

        Context context = new Context(Locale.ENGLISH);
        context.setVariable("appUrl", "https://example.test/paw-2025b-09");
        context.setVariable("resetUrl", "https://example.test/reset-password?token=test");
        context.setVariable("exam", exam);
        context.setVariable("appointment", appointment);
        context.setVariable("prescription", prescription);
        return context;
    }

    private String readResource(String path) throws IOException {
        InputStream stream = getClass().getClassLoader().getResourceAsStream(path);
        assertNotNull("Missing classpath resource " + path, stream);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }
}
