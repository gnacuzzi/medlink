package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.ExamRow;
import ar.edu.itba.paw.model.Appointment;

import java.util.List;
import java.util.UUID;

public interface ExamDao {
    ExamRow findById(UUID id);

    List<ExamRow> findByAppointment(Appointment appointment);

    List<ExamRow> findAll();

    ExamRow create(Appointment appointment, String description, String type, byte[] orderFile);

    ExamRow update(ExamRow examRow);

    void delete(UUID id);
    
    // Additional methods for appointment-less exams
    ExamRow createWithoutAppointment(UUID patientId, UUID medicId, String description, String type, byte[] orderFile);
    
    List<ExamRow> findByPatientId(UUID patientId);
}
