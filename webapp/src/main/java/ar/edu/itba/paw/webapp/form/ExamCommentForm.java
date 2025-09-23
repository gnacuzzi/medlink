package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.UUID;

public class ExamCommentForm {
    @NotNull(message = "{examCommentForm.examId.required}")
    private UUID examId;

    @NotBlank(message = "{examCommentForm.comment.required}")
    @Size(max = 2000, message = "{examCommentForm.comment.maxSize}")
    private String comment;

    public UUID getExamId() {
        return examId;
    }

    public void setExamId(UUID examId) {
        this.examId = examId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
