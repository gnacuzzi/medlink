package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.ExamLinkService;
import ar.edu.itba.paw.model.Exam;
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
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Value("http://localhost:8080")
    private String baseURL;

    private final ExamLinkService examLinkService;

    @Autowired
    public EmailServiceImpl(final ExamLinkService examLinkService) {
        this.examLinkService = examLinkService;
    }

    @Async
    @Override
    public void sendExamUploadedEmail(String to, Exam exam) {
            Locale userLocale = Locale.forLanguageTag("es");
            Object[] subjectArgs = new Object[] { exam.getType() };
            String subject = messageSource.getMessage("email.exam.uploaded.subject", subjectArgs, userLocale);

            Map<String, Object> examVm = new HashMap<>();
            Map<String, Object> patientVm = new HashMap<>();
            patientVm.put("firstName", exam.getPatient().getUser().getFirstName());
            patientVm.put("lastName", exam.getPatient().getUser().getLastName());
            examVm.put("patient", patientVm);
            examVm.put("studyType", exam.getType());
            examVm.put("examId", exam.getId());
            Map<String, Object> medicVm = new HashMap<>();
            medicVm.put("firstName", exam.getMedic().getUser().getFirstName());
            medicVm.put("lastName", exam.getMedic().getUser().getLastName());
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

            Context ctx = new Context(userLocale);
            ctx.setVariable("exam", examVm);

            String html = templateEngine.process("mail/examUploadedEmailTemplate", ctx);
            sendHtmlEmail(to, subject, html);
    }

    @Async
    @Override
    public void sendExamRequestEmail(String to, Exam exam) {
        Locale userLocale = Locale.forLanguageTag("es");
        Object[] subjectArgs = new Object[] { exam.getType() };
        String subject = messageSource.getMessage("email.exam.request.subject", subjectArgs, userLocale);

        // Build template variables, matching the template expectations
        Map<String, Object> examVm = new HashMap<>();
        Map<String, Object> patientVm = new HashMap<>();
        patientVm.put("firstName", exam.getPatient().getUser().getFirstName());
        patientVm.put("lastName", exam.getPatient().getUser().getLastName());
        examVm.put("patient", patientVm);
        examVm.put("studyType", exam.getType());
        Map<String, Object> medicVm = new HashMap<>();
        medicVm.put("firstName", exam.getMedic().getUser().getFirstName());
        medicVm.put("lastName", exam.getMedic().getUser().getLastName());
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

        Context ctx = new Context(userLocale);
        ctx.setVariable("exam", examVm);

        String html = templateEngine.process("mail/examRequestEmailTemplate", ctx);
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
            // fallback to plain email if HTML fails
            //sendPlainEmail(to, subject, htmlBody);
        }
    }

}
