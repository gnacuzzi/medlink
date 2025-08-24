package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.ExamLink;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ExamLinkService {
    ExamLink findById(UUID id);

    ExamLink findByLink(String link);

    List<ExamLink> findByExamId(UUID examId);

    List<ExamLink> findByExpiresAtBefore(LocalDateTime dateTime);

    List<ExamLink> findAll();

    ExamLink create(UUID examId, String link, LocalDateTime expiresAt);

    ExamLink update(ExamLink examLink);

    void delete(UUID id);
}
