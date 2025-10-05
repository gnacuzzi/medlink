package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring4.SpringTemplateEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.mail.util.ByteArrayDataSource;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    @Qualifier("emailMessageSource")
    private MessageSource messageSource;

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Value("${app.base.url}")
    private String baseURL;

    //todo: chequear que es legal
    private final FileService fileService;

    @Autowired
    public EmailServiceImpl(final FileService fileService) {
        this.fileService = fileService;
    }

    @Async
    @Override
    public void sendExamUploadedEmail(String to, Exam exam, String userLocale) {
            Locale locale = userLocale != null ? Locale.forLanguageTag(userLocale) : Locale.forLanguageTag("en");
            LOGGER.info("Sending exam uploaded email to: {} for exam ID: {}, type: {}", to, exam.getId(), exam.getType());
            Object[] subjectArgs = new Object[] { exam.getType() };
            String subject = messageSource.getMessage("email.exam.uploaded.subject", subjectArgs, locale);

            Map<String, Object> examVm = new HashMap<>();
            Map<String, Object> patientVm = new HashMap<>();
            patientVm.put("firstName", exam.getPatient().getFirstName());
            patientVm.put("lastName", exam.getPatient().getLastName());
            examVm.put("patient", patientVm);
            examVm.put("studyType", exam.getType());
            examVm.put("examId", exam.getId());
            Map<String, Object> medicVm = new HashMap<>();
            medicVm.put("firstName", exam.getMedic().getFirstName());
            medicVm.put("lastName", exam.getMedic().getLastName());
            examVm.put("requestingDoctor", medicVm);
            // Add patient note and status fields that the template expects (set to null since not available in model)
            examVm.put("patientNote", null);
            examVm.put("status", null);
            // Optional deeplink to the exam in the app (relative URL)
            examVm.put("actionUrl", baseURL + "/exams/" + exam.getId());
            LocalDateTime updatedAt = exam.getUpdatedAt();
            if (updatedAt != null) {
                // Adjust for Argentina timezone (GMT-3) - subtract 3 hours
                LocalDateTime adjustedTime = updatedAt.minusHours(3);
                Date uploadedDate = java.sql.Timestamp.valueOf(adjustedTime);
                examVm.put("uploadedAt", uploadedDate);
            }

            Context ctx = new Context(locale);
            ctx.setVariable("exam", examVm);

            LOGGER.info("Processing exam uploaded email template for patient: {} {}, medic: {} {}",
                       exam.getPatient().getFirstName(), exam.getPatient().getLastName(),
                       exam.getMedic().getFirstName(), exam.getMedic().getLastName());
            String html = templateEngine.process("mail/examUploadedEmailTemplate", ctx);
            sendHtmlEmail(to, subject, html);
            LOGGER.info("Successfully sent exam uploaded email to: {} for exam ID: {}", to, exam.getId());
    }

    @Async
    @Override
    public void sendExamRequestEmail(String to, Exam exam, String userLocale) {
        Locale locale = userLocale != null ? Locale.forLanguageTag(userLocale) : Locale.forLanguageTag("en");
        LOGGER.info("Sending exam request email to: {} for exam ID: {}, type: {}", to, exam.getId(), exam.getType());
        Object[] subjectArgs = new Object[] { exam.getType() };
        String subject = messageSource.getMessage("email.exam.request.subject", subjectArgs, locale);

        // Build template variables, matching the template expectations
        Map<String, Object> examVm = new HashMap<>();
        Map<String, Object> patientVm = new HashMap<>();
        patientVm.put("firstName", exam.getPatient().getFirstName());
        patientVm.put("lastName", exam.getPatient().getLastName());
        examVm.put("patient", patientVm);
        examVm.put("studyType", exam.getType());
        Map<String, Object> medicVm = new HashMap<>();
        medicVm.put("firstName", exam.getMedic().getFirstName());
        medicVm.put("lastName", exam.getMedic().getLastName());
        examVm.put("requestingDoctor", medicVm);
        examVm.put("examId", exam.getId());
        // Optional deeplink to the exam in the app (relative URL)
        examVm.put("actionUrl", baseURL + "/exams/upload-result/" + exam.getId());
        LocalDateTime createdAt = exam.getCreatedAt();
        if (createdAt != null) {
            // Adjust for Argentina timezone (GMT-3) - subtract 3 hours
            LocalDateTime adjustedTime = createdAt.minusHours(3);
            Date requestDate = java.sql.Timestamp.valueOf(adjustedTime);
            examVm.put("requestDate", requestDate);
        }

        Context ctx = new Context(locale);
        ctx.setVariable("appUrl", baseURL);
        ctx.setVariable("exam", examVm);

        String html = templateEngine.process("mail/examRequestEmailTemplate", ctx);
        
        List<File> orderFiles = exam.getOrderFiles();
        List<File> completeOrderFiles = new ArrayList<>();
        LOGGER.info("Processing {} order files for exam request email", orderFiles != null ? orderFiles.size() : 0);

        if (orderFiles != null) {
            for (File file : orderFiles) {

                if (file.getFile() == null && file.getId() != null) {
                    File completeFile = fileService.findById(file.getId());
                    if (completeFile != null && completeFile.getFile() != null) {
                        completeOrderFiles.add(completeFile);
                        LOGGER.info("Added complete file {} to attachments", completeFile.getFilename());
                    } else {
                        LOGGER.warn("Could not load complete file for ID: {}", file.getId());
                    }
                } else if (file.getFile() != null) {
                    completeOrderFiles.add(file);
                    LOGGER.info("Added file {} to attachments", file.getFilename());
                }
            }
        }
        
        LOGGER.info("Sending exam request email with {} attachments to: {}", completeOrderFiles.size(), to);
        sendHtmlEmailWithAttachments(to, subject, html, completeOrderFiles);
        LOGGER.info("Successfully sent exam request email to: {} for exam ID: {}", to, exam.getId());
    }

    @Async
    @Override
    public void sendExamCommentAddedEmail(String to, Exam exam, String userLocale) {
        Locale locale = userLocale != null ? Locale.forLanguageTag(userLocale) : Locale.forLanguageTag("en");
        LOGGER.info("Sending exam comment added email to: {} for exam ID: {}, type: {}", to, exam.getId(), exam.getType());
        Object[] subjectArgs = new Object[] { exam.getType() };
        String subject = messageSource.getMessage("email.exam.comment.subject", subjectArgs, locale);

        // Build template variables, matching the template expectations
        Map<String, Object> examVm = new HashMap<>();
        Map<String, Object> patientVm = new HashMap<>();
        patientVm.put("firstName", exam.getPatient().getFirstName());
        patientVm.put("lastName", exam.getPatient().getLastName());
        examVm.put("patient", patientVm);
        examVm.put("studyType", exam.getType());
        Map<String, Object> medicVm = new HashMap<>();
        medicVm.put("firstName", exam.getMedic().getFirstName());
        medicVm.put("lastName", exam.getMedic().getLastName());
        examVm.put("requestingDoctor", medicVm);
        examVm.put("examId", exam.getId());
        examVm.put("observations", exam.getResultResponse());
        // Optional deeplink to the exam in the app (relative URL)
        examVm.put("actionUrl", baseURL + "/exams/" + exam.getId());
        LocalDateTime updatedAt = exam.getUpdatedAt();
        if (updatedAt != null) {
            // Adjust for Argentina timezone (GMT-3) - subtract 3 hours
            LocalDateTime adjustedTime = updatedAt.minusHours(3);
            Date commentDate = java.sql.Timestamp.valueOf(adjustedTime);
            examVm.put("commentDate", commentDate);
        }

        Context ctx = new Context(locale);
        ctx.setVariable("appUrl", baseURL);
        ctx.setVariable("exam", examVm);

        LOGGER.info("Processing exam comment email template with observations for exam ID: {}", exam.getId());
        String html = templateEngine.process("mail/examCommentAddedEmailTemplate", ctx);
        sendHtmlEmail(to, subject, html);
        LOGGER.info("Successfully sent exam comment email to: {} for exam ID: {}", to, exam.getId());
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        LOGGER.info("Sending HTML email to: {} with subject: {}", to, subject);
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(mimeMessage);
            LOGGER.info("Successfully sent HTML email to: {}", to);
        } catch (MessagingException e) {
            LOGGER.error("Failed to send HTML email to: {} - {}", to, e.getMessage());
            //sendPlainEmail(to, subject, htmlBody);
        }
    }

    private void sendHtmlEmailWithAttachments(String to, String subject, String htmlBody, List<File> attachments) {
        LOGGER.info("Sending HTML email with {} attachments to: {}", attachments != null ? attachments.size() : 0, to);
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            
            if (attachments != null && !attachments.isEmpty()) {
                for (File file : attachments) {
                    if (file != null && file.getFile() != null && file.getFilename() != null) {
                        helper.addAttachment(file.getFilename(), new ByteArrayDataSource(
                            file.getFile(), "application/octet-stream"));
                        LOGGER.info("Attached file: {} to email for: {}", file.getFilename(), to);
                    } else {
                        LOGGER.warn("Skipped invalid attachment for email to: {}", to);
                    }
                }
            } else {
                LOGGER.info("No attachments to add for email to: {}", to);
            }
            
            mailSender.send(mimeMessage);
            LOGGER.info("Successfully sent HTML email with attachments to: {}", to);
        } catch (MessagingException e) {
            LOGGER.error("Failed to send HTML email with attachments to: {} - {}", to, e.getMessage());
            //sendPlainEmail(to, subject, htmlBody);
        }
    }

    @Override
    public void sendPasswordReset(String toEmail, String resetUrl, String userLocale) {
        Locale locale = userLocale != null ? Locale.forLanguageTag(userLocale) : Locale.forLanguageTag("en");
        String subject = messageSource.getMessage("email.password.reset.subject", null, locale);
        LOGGER.info("Sending password reset email to: {}", toEmail);

        Context ctx = new Context(locale);
        ctx.setVariable("resetUrl", resetUrl);
        ctx.setVariable("appUrl", baseURL);

        LOGGER.info("Processing password reset email template for: {}", toEmail);
        String html = templateEngine.process("mail/passwordResetEmailTemplate", ctx);
        sendHtmlEmail(toEmail, subject, html);
        LOGGER.info("Successfully sent password reset email to: {}", toEmail);
    }

    @Async
    @Override
    public void sendAppointmentCreatedEmail(String to, Appointment appointment, String userLocale) {
        LOGGER.info("=== EMAIL SERVICE CALLED ===");
        LOGGER.info("sendAppointmentCreatedEmail - to: {}, appointmentId: {}, locale: {}", to, appointment.getId(), userLocale);
        
        Locale locale = userLocale != null ? Locale.forLanguageTag(userLocale) : Locale.forLanguageTag("en");
        LOGGER.info("Using locale: {} (original userLocale: {})", locale, userLocale);
        LOGGER.info("Sending appointment created email to: {} for appointment ID: {}", to, appointment.getId());
        String subject = messageSource.getMessage("email.appointment.created.subject", null, locale);
        LOGGER.info("Email subject: {}", subject);

        Map<String, Object> appointmentVm = new HashMap<>();
        Map<String, Object> patientVm = new HashMap<>();
        patientVm.put("firstName", appointment.getPatient().getFirstName());
        patientVm.put("lastName", appointment.getPatient().getLastName());
        appointmentVm.put("patient", patientVm);
        
        Map<String, Object> medicVm = new HashMap<>();
        medicVm.put("firstName", appointment.getMedic().getFirstName());
        medicVm.put("lastName", appointment.getMedic().getLastName());
        medicVm.put("specialty", appointment.getMedic().getSpecialty());
        appointmentVm.put("medic", medicVm);
        
        appointmentVm.put("appointmentId", appointment.getId());
        appointmentVm.put("appointmentAt", appointment.getAppointmentAt());
        appointmentVm.put("reason", appointment.getReason());
        appointmentVm.put("duration", appointment.getDuration());
        
        appointmentVm.put("actionUrl", baseURL + "/appointments/" + appointment.getId());

        Context ctx = new Context(locale);
        ctx.setVariable("appUrl", baseURL);
        ctx.setVariable("appointment", appointmentVm);

        LOGGER.info("Processing appointment created email template for appointment ID: {}", appointment.getId());
        String html = templateEngine.process("mail/appointmentCreatedPatientEmailTemplate", ctx);
        LOGGER.info("Template processed, HTML length: {}", html != null ? html.length() : "null");
        
        LOGGER.info("About to call sendHtmlEmail...");
        sendHtmlEmail(to, subject, html);
        LOGGER.info("Successfully sent appointment created email to: {} for appointment ID: {}", to, appointment.getId());
        LOGGER.info("=== EMAIL SERVICE COMPLETED ===");
    }

    @Async
    @Override
    public void sendAppointmentCreatedEmailToMedic(String to, Appointment appointment, String userLocale) {
        LOGGER.info("=== EMAIL SERVICE CALLED FOR MEDIC ===");
        LOGGER.info("sendAppointmentCreatedEmailToMedic - to: {}, appointmentId: {}, locale: {}", to, appointment.getId(), userLocale);
        
        Locale locale = userLocale != null ? Locale.forLanguageTag(userLocale) : Locale.forLanguageTag("en");
        LOGGER.info("Using locale for medic: {} (original userLocale: {})", locale, userLocale);
        LOGGER.info("Sending appointment created email to medic: {} for appointment ID: {}", to, appointment.getId());
        String subject = messageSource.getMessage("email.appointment.created.subject", null, locale);
        LOGGER.info("Email subject: {}", subject);

        // Build template variables
        Map<String, Object> appointmentVm = new HashMap<>();
        Map<String, Object> patientVm = new HashMap<>();
        patientVm.put("firstName", appointment.getPatient().getFirstName());
        patientVm.put("lastName", appointment.getPatient().getLastName());
        appointmentVm.put("patient", patientVm);
        
        Map<String, Object> medicVm = new HashMap<>();
        medicVm.put("firstName", appointment.getMedic().getFirstName());
        medicVm.put("lastName", appointment.getMedic().getLastName());
        medicVm.put("specialty", appointment.getMedic().getSpecialty());
        appointmentVm.put("medic", medicVm);
        
        appointmentVm.put("appointmentId", appointment.getId());
        appointmentVm.put("appointmentAt", appointment.getAppointmentAt());
        appointmentVm.put("reason", appointment.getReason());
        appointmentVm.put("duration", appointment.getDuration());
        
        // Add action URL to view appointment details
        appointmentVm.put("actionUrl", baseURL + "/appointments/" + appointment.getId());

        Context ctx = new Context(locale);
        ctx.setVariable("appUrl", baseURL);
        ctx.setVariable("appointment", appointmentVm);

        LOGGER.info("Processing appointment created email template for medic - appointment ID: {}", appointment.getId());
        String html = templateEngine.process("mail/appointmentCreatedMedicEmailTemplate", ctx);
        LOGGER.info("Template processed, HTML length: {}", html != null ? html.length() : "null");
        
        LOGGER.info("About to call sendHtmlEmail...");
        sendHtmlEmail(to, subject, html);
        LOGGER.info("Successfully sent appointment created email to medic: {} for appointment ID: {}", to, appointment.getId());
        LOGGER.info("=== EMAIL SERVICE COMPLETED FOR MEDIC ===");
    }

    @Async
    @Override
    public void sendWelcomePatientEmail(String to, String userLocale) {
        Locale locale;
        if (userLocale != null && !userLocale.trim().isEmpty()) {
            String trimmedLocale = userLocale.trim();
            
            // Handle common Spanish locale formats
            if (trimmedLocale.equalsIgnoreCase("español") || trimmedLocale.equalsIgnoreCase("spanish")) {
                locale = new Locale("es", "ES");
            } else if (trimmedLocale.equals("es") || trimmedLocale.equals("es-ES") || trimmedLocale.equals("es_ES")) {
                locale = new Locale("es", "ES");
            } else {
                try {
                    locale = Locale.forLanguageTag(trimmedLocale);
                } catch (Exception e) {
                    locale = Locale.ENGLISH;
                }
            }
        } else {
            locale = Locale.ENGLISH;
        }
        
        String subject = messageSource.getMessage("email.welcome.patient.title", null, locale);
        
        Context ctx = new Context(locale);
        ctx.setVariable("appUrl", baseURL);
        
        String html = templateEngine.process("mail/welcomePatientEmailTemplate", ctx);
        sendHtmlEmail(to, subject, html);
        LOGGER.info("Successfully sent welcome email to patient: {}", to);
    }

    @Async
    @Override
    public void sendWelcomeMedicEmail(String to, String userLocale) {
        Locale locale;
        if (userLocale != null && !userLocale.trim().isEmpty()) {
            String trimmedLocale = userLocale.trim();
            
            // Handle common Spanish locale formats
            if (trimmedLocale.equalsIgnoreCase("español") || trimmedLocale.equalsIgnoreCase("spanish")) {
                locale = new Locale("es", "ES");
            } else if (trimmedLocale.equals("es") || trimmedLocale.equals("es-ES") || trimmedLocale.equals("es_ES")) {
                locale = new Locale("es", "ES");
            } else {
                try {
                    locale = Locale.forLanguageTag(trimmedLocale);
                } catch (Exception e) {
                    locale = Locale.ENGLISH;
                }
            }
        } else {
            locale = Locale.ENGLISH;
        }
        
        String subject = messageSource.getMessage("email.welcome.medic.title", null, locale);
        
        Context ctx = new Context(locale);
        ctx.setVariable("appUrl", baseURL);
        
        String html = templateEngine.process("mail/welcomeMedicEmailTemplate", ctx);
        sendHtmlEmail(to, subject, html);
        LOGGER.info("Successfully sent welcome email to medic: {}", to);
    }
}
