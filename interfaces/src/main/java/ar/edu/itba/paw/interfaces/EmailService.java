package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Exam;

public interface EmailService {
    void sendExamRequestEmail(String to, Exam exam);
    void sendExamUploadedEmail(String to, Exam exam);
    void sendExamCommentAddedEmail(String to, Exam exam);
    void sendPasswordReset(String toEmail, String resetUrl);

}
