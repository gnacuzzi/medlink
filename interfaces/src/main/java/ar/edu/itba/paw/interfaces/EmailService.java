package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Prescription;

import java.util.List;

public interface EmailService {
    void sendExamRequestEmail(String to, Exam exam, List<File> orderFiles, String userLocale);
    void sendExamUploadedEmail(String to, Exam exam, String userLocale);
    void sendExamCommentAddedEmail(String to, Exam exam, String userLocale);
    void sendPasswordReset(String toEmail, String resetUrl, String userLocale);
    void sendAppointmentCreatedEmail(String to, AppointmentEmail appointment, String userLocale);
    void sendAppointmentCreatedEmailToMedic(String to, AppointmentEmail appointment, String userLocale);
    void sendWelcomePatientEmail(String to, String userLocale);
    void sendWelcomeMedicEmail(String to, String userLocale);
    void sendPrescriptionRequestEmail(String to, Prescription prescription, String userLocale);
}
