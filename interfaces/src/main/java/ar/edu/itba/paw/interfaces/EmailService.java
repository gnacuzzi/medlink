package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Exam;

public interface EmailService {
    void sendExamRequestEmail(String to, Exam exam, String userLocale);
    void sendExamUploadedEmail(String to, Exam exam, String userLocale);
    void sendExamCommentAddedEmail(String to, Exam exam, String userLocale);
    void sendPasswordReset(String toEmail, String resetUrl, String userLocale);

}
