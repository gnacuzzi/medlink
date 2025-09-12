package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.dto.CreateExamRequestDto;
import ar.edu.itba.paw.model.dto.PaginatedResult;
import ar.edu.itba.paw.model.dto.UpdateExamRequestDto;

import java.util.List;
import java.util.UUID;

public interface ExamService {
    Exam findById(UUID id);

    List<Exam> findAll(UUID appointmentId, UUID patientId, String type);

    PaginatedResult<Exam> findAllPaginated(UUID appointmentId, UUID patientId, String type, int page, int pageSize);

    Exam create(CreateExamRequestDto createExamRequestDto);

    void addResultFiles(UUID examId, List<File> resultFiles);

    void removeResultFile(UUID examId, UUID fileId);

    Exam update(UUID id, UpdateExamRequestDto updateExamRequestDto);

    void delete(UUID id);
}
