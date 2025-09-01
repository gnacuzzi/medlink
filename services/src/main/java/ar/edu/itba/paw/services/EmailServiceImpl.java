package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.model.Exam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring4.SpringTemplateEngine;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private SpringTemplateEngine thymeleafTemplateEngine;

    @Autowired
    private MessageSource messageSource;

    private void sendHtmlEmail(String to, String subject, String template, Locale locale, Map<String, Object> variables) {
        try{
            final Context ctx = new Context(locale);
            ctx.setVariables(variables);
            final String htmlContent = thymeleafTemplateEngine.process(template, ctx);

            final MimeMessage message = mailSender.createMimeMessage();
            final MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
        }catch (MessagingException e) {

        }

    }

    //chequear esto una vez que se meta el coso de los estudios
    @Async
    @Override
    public void sendExamRequestEmail(String to, Exam exam) {
        Locale userLocale = new Locale("es");//(exam.getPatient().getLanguage().toString()); //en realidad va esto pero no tenemos idiomas todavia
        final String subject = messageSource.getMessage("email.exam.request.subject", null, userLocale);
        Map<String, Object> variables = new HashMap<>();
        variables.put("exam", exam);
        //mas variables?
        sendHtmlEmail(to, subject, "examRequestEmailTemplate", userLocale, variables);
    }

}
