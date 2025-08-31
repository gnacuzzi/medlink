package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Exam;

public interface EmailService {
    void sendExamRequestEmail(String to, Exam exam);
    void sendTestEmail(String to, String subject, String message);
}
