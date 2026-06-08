package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.UpdateExamDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class UpdateExamHandler {

    private final ExamService examService;
    private final FileService fileService;

    public UpdateExamHandler(final ExamService examService,
                             final FileService fileService) {
        this.examService = examService;
        this.fileService = fileService;
    }

    public Exam handle(final String id, final UpdateExamDto requestDto, final PawUserDetails principal) {
        final UUID examId = parseUuidOrNull(id);
        if (examId == null) {
            throw new InvalidParameterException("Invalid exam id");
        }

        final Exam existing = examService.findById(examId)
                .orElseThrow(() -> new InvalidParameterException("Exam not found"));

        if (principal != null && principal.isPatient()) {
            if (requestDto.getResultComment() != null || requestDto.getStatus() != null) {
                throw new ForbiddenOperationException();
            }
            syncResultFiles(existing, requestDto.getResultFileIds());
        } else if (principal != null && principal.isMedic()) {
            if (requestDto.getResultFileIds() != null) {
                throw new ForbiddenOperationException();
            }

            if (requestDto.getStatus() != null && parseApiStatusOrNull(requestDto.getStatus()) == null) {
                throw new InvalidParameterException("Invalid exam status");
            }

            final String resultComment = trimToNull(requestDto.getResultComment());
            examService.update(examId, existing.getDescription(), existing.getType(), resultComment);
        } else {
            throw new ForbiddenOperationException();
        }

        return examService.findById(examId)
                .orElseThrow(() -> new InvalidParameterException("Exam not found"));
    }

    private void syncResultFiles(final Exam exam, final List<String> desiredFileIds) {
        if (desiredFileIds == null) {
            return;
        }

        final Set<UUID> desiredIds = desiredFileIds.stream()
                .map(this::parseUuidOrNull)
                .collect(Collectors.toSet());
        if (desiredIds.contains(null)) {
            throw new InvalidParameterException("Invalid file id");
        }

        final List<File> existingFiles = exam.getResultFiles() == null ? Collections.emptyList() : exam.getResultFiles();
        final Set<UUID> existingIds = existingFiles.stream()
                .map(File::getId)
                .collect(Collectors.toSet());

        for (final File existingFile : existingFiles) {
            if (!desiredIds.contains(existingFile.getId())) {
                examService.removeResultFile(exam.getId(), existingFile.getId());
            }
        }

        final List<File> newFiles = new ArrayList<>();
        for (final UUID desiredId : desiredIds) {
            if (!existingIds.contains(desiredId)) {
                final File file = fileService.findById(desiredId)
                        .orElseThrow(() -> new InvalidParameterException("File not found"));
                newFiles.add(new File(file.getFilename(), file.getFile()));
            }
        }

        if (!newFiles.isEmpty()) {
            examService.addResultFiles(exam.getId(), newFiles);
        }
    }

    private ExamStatus parseApiStatusOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        final String normalized = value.trim().toUpperCase();
        if ("RESULTS_AVAILABLE".equals(normalized)) {
            return ExamStatus.PENDING_DOCTOR;
        }

        try {
            return ExamStatus.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private UUID parseUuidOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String trimToNull(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static class ForbiddenOperationException extends RuntimeException {
    }
}
