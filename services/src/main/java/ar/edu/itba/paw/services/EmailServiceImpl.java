package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import org.springframework.beans.factory.annotation.Value;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring4.SpringTemplateEngine;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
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

            String html = templateEngine.process("mail/examUploadedEmailTemplate", ctx);
            sendHtmlEmail(to, subject, html);
    }

    @Async
    @Override
    public void sendExamRequestEmail(String to, Exam exam, String userLocale) {
        Locale locale = userLocale != null ? Locale.forLanguageTag(userLocale) : Locale.forLanguageTag("en");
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
        
        if (orderFiles != null) {
            for (File file : orderFiles) {

                if (file.getFile() == null && file.getId() != null) {
                    File completeFile = fileService.findById(file.getId());
                    if (completeFile != null && completeFile.getFile() != null) {
                        completeOrderFiles.add(completeFile);
                    }
                } else if (file.getFile() != null) {
                    completeOrderFiles.add(file);
                }
            }
        }
        
        sendHtmlEmailWithAttachments(to, subject, html, completeOrderFiles);
    }

    @Async
    @Override
    public void sendExamCommentAddedEmail(String to, Exam exam, String userLocale) {
        Locale locale = userLocale != null ? Locale.forLanguageTag(userLocale) : Locale.forLanguageTag("en");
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

        String html = templateEngine.process("mail/examCommentAddedEmailTemplate", ctx);
        sendHtmlEmail(to, subject, html);
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            //sendPlainEmail(to, subject, htmlBody);
        }
    }

    private void sendHtmlEmailWithAttachments(String to, String subject, String htmlBody, List<File> attachments) {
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
                    }
                }
            } else {
            }
            
            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            //sendPlainEmail(to, subject, htmlBody);
        }
    }

    @Override
    public void sendPasswordReset(String toEmail, String resetUrl, String userLocale) {
        Locale locale = userLocale != null ? Locale.forLanguageTag(userLocale) : Locale.forLanguageTag("en");
        String subject = messageSource.getMessage("email.password.reset.subject", null, locale);

        Context ctx = new Context(locale);
        ctx.setVariable("resetUrl", resetUrl);
        ctx.setVariable("appUrl", baseURL);

        String html = templateEngine.process("mail/passwordResetEmailTemplate", ctx);
        sendHtmlEmail(toEmail, subject, html);
    }
}
