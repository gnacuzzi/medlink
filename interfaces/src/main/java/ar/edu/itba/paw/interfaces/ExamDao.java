package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Exam;

import java.util.List;
import java.util.UUID;

public interface ExamDao {
    Exam findById(UUID id);

    List<Exam> findAll(UUID appointmentId, UUID patientId, String type);

    Exam create(Exam exam, UUID orderFolderId, UUID resultFolderId);

    UUID getResultsFolderId(UUID examId);

    Exam update(UUID id, Exam exam);

    void delete(UUID id);
}
