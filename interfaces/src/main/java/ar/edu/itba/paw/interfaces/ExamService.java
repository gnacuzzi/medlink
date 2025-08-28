package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Appointment;

import java.util.List;
import java.util.UUID;

public interface ExamService {
    Exam findById(UUID id);

    List<Exam> findByAppointment(Appointment appointment);

    List<Exam> findAll();

    Exam create(Appointment appointment, String description, String type, byte[] orderFile);

    Exam update(Exam exam);

    void delete(UUID id);
    
    // Business logic methods
    Exam createWithoutAppointment(UUID patientId, UUID medicId, String description, String type, byte[] orderFile);
    
    Exam uploadResult(UUID examId, byte[] resultFile);
    
    List<Exam> findByPatientId(UUID patientId);
}
