package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.ExamLinkRow;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ExamLinkDao {
    ExamLinkRow findById(UUID id);

    ExamLinkRow findByLink(String link);

    List<ExamLinkRow> findByExamId(UUID examId);

    List<ExamLinkRow> findByExpiresAtBefore(LocalDateTime dateTime);

    List<ExamLinkRow> findAll();

    ExamLinkRow create(UUID examId, String link, LocalDateTime expiresAt);

    ExamLinkRow update(ExamLinkRow examLinkRow);

    void delete(UUID id);
}
