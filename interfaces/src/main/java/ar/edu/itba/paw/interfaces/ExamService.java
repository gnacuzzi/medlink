package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.dto.CreateExamRequestDto;
import ar.edu.itba.paw.model.dto.ExamDto;
import ar.edu.itba.paw.model.dto.PaginatedResult;
import ar.edu.itba.paw.model.dto.UpdateExamRequestDto;

import java.util.List;
import java.util.UUID;

public interface ExamService {
    ExamDto findById(UUID id);

    List<ExamDto> findAll(UUID appointmentId, UUID patientId, String type);

    PaginatedResult<ExamDto> findAllPaginated(UUID appointmentId, UUID patientId, String type, int page, int pageSize);

    ExamDto create(CreateExamRequestDto createExamRequestDto);

    void addResultFiles(UUID examId, List<File> resultFiles);

    void removeResultFile(UUID examId, UUID fileId);

    ExamDto update(UUID id, UpdateExamRequestDto updateExamRequestDto);

    void delete(UUID id);
}
