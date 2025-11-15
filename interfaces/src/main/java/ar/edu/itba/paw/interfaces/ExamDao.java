package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.model.PaginatedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExamDao {
    Optional<Exam> findById(UUID id);

    List<Exam> findAll(UUID appointmentId, UUID patientId, String type, ExamStatus status);

    PaginatedResult<Exam> findAllPaginated(UUID appointmentId, UUID patientId, String type, UUID medicId,
            ExamStatus status, int page, int pageSize);
    
    long countUniqueMedicsByPatient(UUID patientId);

    Exam create(UUID patientId, UUID medicId, UUID appointmentId, 
                String description, String type, 
                UUID orderFolderId, UUID resultFolderId);

    UUID getResultsFolderId(UUID examId);

    boolean isFileOwnedByPatientUsername(UUID fileId, String username);

    boolean isFileOwnedByMedicUsername(UUID fileId, String username);

    boolean hasExamBetweenMedicAndPatient(UUID patientId, String medicEmail);

    long countPendingExamsByMedic(UUID medicId);

    long countPendingExamsByPatient(UUID patientId);

    List<Exam> findPendingExamsByPatient(UUID patientId, int limit);

    PaginatedResult<Exam> findPendingObservationsExamsByMedic(UUID medicId, int page, int pageSize);

    long countPendingObservationsExamsByMedic(UUID medicId);

    Exam update(UUID id, String description, String type, String resultResponse);

    void updateStatus(UUID id, ExamStatus status);

    void delete(UUID id);
}
