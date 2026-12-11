package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentEmail;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import org.junit.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.util.ReflectionUtils;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring4.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.Part;
import javax.mail.internet.MimeMessage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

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

    @Test
    public void bothAppointmentEmailsKeepTheBookedTimeAndShowGmtMinusThree() throws Exception {
        List<MimeMessage> sent = new ArrayList<>();
        EmailServiceImpl emails = emailService(sent);
        Appointment appointment = new Appointment(medic(), patient(), LocalDateTime.of(2026, 12, 7, 1, 30), "Checkup");
        appointment.setId(UUID.randomUUID());

        AppointmentEmail notification = AppointmentEmail.from(appointment);
        emails.sendAppointmentCreatedEmail("patient@example.test", notification, "es");
        emails.sendAppointmentCreatedEmailToMedic("medic@example.test", notification, "en");

        assertEquals(2, sent.size());
        for (MimeMessage message : sent) {
            assertTrue(containsHtml(message, "07/12/2026 01:30 GMT-3"));
        }
    }

    @Test
    public void examEmailsUseTheArgentineDateAndTimeEvenAcrossMidnight() throws Exception {
        List<MimeMessage> sent = new ArrayList<>();
        EmailServiceImpl emails = emailService(sent);
        Exam exam = new Exam();
        exam.setId(UUID.randomUUID());
        exam.setPatient(patient());
        exam.setMedic(medic());
        exam.setType("Laboratory");
        LocalDateTime recorded = LocalDateTime.ofInstant(Instant.parse("2026-12-07T01:30:00Z"), ZoneId.systemDefault());
        exam.setCreatedAt(recorded);
        exam.setUpdatedAt(recorded);

        emails.sendExamRequestEmail("patient@example.test", exam, List.of(), "es");
        emails.sendExamUploadedEmail("medic@example.test", exam, "en");
        emails.sendExamCommentAddedEmail("patient@example.test", exam, "es");

        assertEquals(3, sent.size());
        assertTrue(containsHtml(sent.get(0), "06/12/2026"));
        assertTrue(containsHtml(sent.get(1), "06/12/2026 22:30 GMT-3"));
        assertTrue(containsHtml(sent.get(2), "06/12/2026 22:30 GMT-3"));
    }

    @Test
    public void examRequestEmailIncludesTheOrderAttachmentAndTheLink() throws Exception {
        List<MimeMessage> sent = new ArrayList<>();
        EmailServiceImpl emails = emailService(sent);
        Exam exam = new Exam();
        exam.setId(UUID.randomUUID());
        exam.setPatient(patient());
        exam.setMedic(medic());
        exam.setType("Laboratory");
        byte[] bytes = "%PDF-1.4\nTest order\n%%EOF\n".getBytes(StandardCharsets.UTF_8);

        emails.sendExamRequestEmail("patient@example.test", exam, List.of(new File("order.pdf", bytes)), "es");

        assertEquals(1, sent.size());
        MimeMessage message = sent.get(0);
        assertTrue(containsHtml(message, "/exams/upload?id=" + exam.getId()));
        Multipart body = (Multipart) message.getContent();
        assertEquals(2, body.getCount());
        Part attachment = body.getBodyPart(1);
        assertEquals(Part.ATTACHMENT, attachment.getDisposition());
        assertEquals("order.pdf", attachment.getFileName());
        assertArrayEquals(new String[]{"base64"}, attachment.getHeader("Content-Transfer-Encoding"));
        try (InputStream content = attachment.getInputStream()) {
            assertArrayEquals(bytes, content.readAllBytes());
        }
    }

    private boolean containsHtml(Part part, String text) throws IOException, MessagingException {
        Object content = part.getContent();
        if (content instanceof Multipart body) {
            for (int i = 0; i < body.getCount(); i++) {
                if (containsHtml(body.getBodyPart(i), text)) {
                    return true;
                }
            }
            return false;
        }
        return content instanceof String html && html.contains(text);
    }

    private EmailServiceImpl emailService(List<MimeMessage> sent) {
        EmailServiceImpl service = new EmailServiceImpl(mock(FileService.class),
                new ApplicationUrlBuilder("https://example.test/paw-2025b-09"));
        setField(service, "fromEmail", "medlink@example.test");
        setField(service, "templateEngine", templateEngine());
        setField(service, "messageSource", templateMessages());
        setField(service, "mailSender", new JavaMailSenderImpl() {
            @Override
            public void send(MimeMessage message) {
                sent.add(message);
            }
        });
        return service;
    }

    private void setField(EmailServiceImpl service, String name, Object value) {
        Field field = ReflectionUtils.findField(EmailServiceImpl.class, name);
        assertNotNull(field);
        ReflectionUtils.makeAccessible(field);
        ReflectionUtils.setField(field, service, value);
    }

    private Patient patient() {
        Patient patient = new Patient();
        User user = new User();
        user.setFirstName("Pat");
        user.setLastName("Ient");
        patient.setUser(user);
        return patient;
    }

    private Medic medic() {
        Medic medic = new Medic();
        User user = new User();
        user.setFirstName("Doc");
        user.setLastName("Tor");
        medic.setUser(user);
        return medic;
    }

    private SpringTemplateEngine templateEngine() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding(StandardCharsets.UTF_8.name());

        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        engine.setTemplateEngineMessageSource(templateMessages());
        return engine;
    }

    private ResourceBundleMessageSource templateMessages() {
        ResourceBundleMessageSource messages = new ResourceBundleMessageSource();
        messages.setBasename("i18n/email_messages");
        messages.setDefaultEncoding(StandardCharsets.UTF_8.name());
        return messages;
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
        exam.put("requestDate", "06/12/2026");
        exam.put("uploadedAt", "06/12/2026 22:30 GMT-3");
        exam.put("commentDate", "06/12/2026 22:30 GMT-3");
        exam.put("observations", "Observation");
        exam.put("patientNote", "Note");
        exam.put("status", "READY");
        exam.put("actionUrl", "https://example.test/exam");

        Map<String, Object> appointment = new HashMap<>();
        appointment.put("patient", patient);
        appointment.put("medic", medic);
        appointment.put("appointmentAt", "06/12/2026 22:30 GMT-3");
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
