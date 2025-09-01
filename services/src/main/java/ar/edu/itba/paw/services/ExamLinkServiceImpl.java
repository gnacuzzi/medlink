package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ExamLinkDao;
import ar.edu.itba.paw.interfaces.ExamLinkService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.model.ExamLink;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.dto.ExamLinkRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ExamLinkServiceImpl implements ExamLinkService {

    private final ExamLinkDao examLinkDao;
    private final ExamService examService;

    @Autowired
    public ExamLinkServiceImpl(final ExamLinkDao examLinkDao, final ExamService examService) {
        this.examLinkDao = examLinkDao;
        this.examService = examService;
    }

    @Override
    public ExamLink findById(UUID id) {
        ExamLinkRow row = examLinkDao.findById(id);
        if (row == null)
            return null;
        return buildExamLinkFromRow(row);
    }

    @Override
    public ExamLink findByLink(String link) {
        ExamLinkRow row = examLinkDao.findByLink(link);
        if (row == null)
            return null;
        return buildExamLinkFromRow(row);
    }

    @Override
    public List<ExamLink> findByExamId(UUID examId) {
        List<ExamLinkRow> rows = examLinkDao.findByExamId(examId);
        return rows.stream()
                .map(this::buildExamLinkFromRow)
                .toList();
    }

    @Override
    public List<ExamLink> findByExpiresAtBefore(LocalDateTime dateTime) {
        List<ExamLinkRow> rows = examLinkDao.findByExpiresAtBefore(dateTime);
        return rows.stream()
                .map(this::buildExamLinkFromRow)
                .toList();
    }

    @Override
    public List<ExamLink> findAll() {
        List<ExamLinkRow> rows = examLinkDao.findAll();
        return rows.stream()
                .map(this::buildExamLinkFromRow)
                .toList();
    }

    @Override
    public ExamLink create(UUID examId, String link, LocalDateTime expiresAt) {
        ExamLinkRow row = examLinkDao.create(examId, link, expiresAt);
        return buildExamLinkFromRow(row);
    }

    @Override
    public ExamLink update(ExamLink examLink) {
        // Convert ExamLink to ExamLinkRow for update
        ExamLinkRow row = new ExamLinkRow();
        row.setId(examLink.getId());
        row.setExamId(examLink.getExam().getId());
        row.setLink(examLink.getLink());
        row.setExpiresAt(examLink.getExpiresAt());
        row.setCreatedAt(examLink.getCreatedAt());
        row.setUpdatedAt(examLink.getUpdatedAt());

        ExamLinkRow updatedRow = examLinkDao.update(row);
        return buildExamLinkFromRow(updatedRow);
    }

    @Override
    public void delete(UUID id) {
        examLinkDao.delete(id);
    }

    private ExamLink buildExamLinkFromRow(ExamLinkRow row) {
        // TODO: implement

        // Exam exam = examService.findById(row.getExamId());
        // if (exam == null) {
        // throw new IllegalStateException("Exam not found for exam link: " +
        // row.getId());
        // }

        // ExamLink examLink = new ExamLink(exam, row.getLink(), row.getExpiresAt());
        // examLink.setId(row.getId());
        // examLink.setCreatedAt(row.getCreatedAt());
        // examLink.setUpdatedAt(row.getUpdatedAt());
        // return examLink;

        return new ExamLink();
    }
}
