package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.PaginatedResult;

import java.util.List;
import java.util.UUID;

public interface ExamDao {
    Exam findById(UUID id);

    List<Exam> findAll(UUID appointmentId, UUID patientId, String type);

    PaginatedResult<Exam> findAllPaginated(UUID appointmentId, UUID patientId, String type, int page, int pageSize, UUID medicId);

    Exam create(Exam exam, UUID orderFolderId, UUID resultFolderId);

    UUID getResultsFolderId(UUID examId);

    Exam update(UUID id, Exam exam);

    void delete(UUID id);
}
