package ar.edu.itba.paw.interfaces;

import java.time.LocalDateTime;
import java.util.function.Predicate;

import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamFilter;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExamService {
        Optional<Exam> findById(UUID id);

        Optional<Exam> findById(UUID id, AuthenticatedActor actor);

        PaginatedResult<Exam> findAll(ExamFilter filter);

        PaginatedResult<Exam> findAll(ExamFilter filter, AuthenticatedActor actor);

        PaginatedResult<Exam> findAll(UUID appointmentId, UUID patientId, String type, UUID medicId,
                        ExamStatus status, int page, int pageSize);

        long countPendingExamsByMedic(UUID medicId);

        PaginatedResult<Exam> findPendingExamsByPatient(UUID patientId, int page, int pageSize);

        long countPendingExamsByPatient(UUID patientId);

        PaginatedResult<Exam> findPendingObservationsExamsByMedic(UUID medicId, int page, int pageSize);

        long countPendingObservationsExamsByMedic(UUID medicId);

        long countUniqueMedicsByPatient(UUID patientId);

        boolean isOwnedByPatientUsername(UUID examId, String username);

        boolean isOwnedByMedicUsername(UUID examId, String username);

        boolean hasExamWithMedic(UUID patientId, String medicUsername);

        boolean isFileOwnedByPatientUsername(UUID fileId, String username);

        boolean isFileOwnedByMedicUsername(UUID fileId, String username);

        Exam create(CreateExamCommand command, AuthenticatedActor actor);

        Exam update(UpdateExamCommand command, AuthenticatedActor actor, Predicate<LocalDateTime> versionMatches);

        Exam create(UUID patientId, UUID medicId, String description, String type, List<File> orderFiles,
                        UUID appointmentId);

        void addResultFiles(UUID examId, List<File> resultFiles);

        void removeResultFile(UUID examId, UUID fileId);

        Exam update(UUID id, String description, String type, String resultResponse);
}
