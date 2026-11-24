package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.ExamStatus;

import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class UpdateExamCommand {

    private final UUID examId;
    private final ExamStatus requestedStatus;
    private final List<UUID> resultFileIds;
    private final String resultComment;

    public UpdateExamCommand(final UUID examId,
                             final ExamStatus requestedStatus,
                             final List<UUID> resultFileIds,
                             final String resultComment) {
        this.examId = examId;
        this.requestedStatus = requestedStatus;
        this.resultFileIds = resultFileIds == null
                ? null
                : Collections.unmodifiableList(new ArrayList<>(resultFileIds));
        this.resultComment = resultComment;
    }

    public UUID getExamId() {
        return examId;
    }

    public ExamStatus getRequestedStatus() {
        return requestedStatus;
    }

    public List<UUID> getResultFileIds() {
        return resultFileIds;
    }

    public String getResultComment() {
        return resultComment;
    }
}
