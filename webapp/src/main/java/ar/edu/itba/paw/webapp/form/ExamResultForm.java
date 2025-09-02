package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public class ExamResultForm {
    @NotNull(message = "{examResultForm.examId.required}")
    private UUID examId;

    @NotEmpty(message = "{examResultForm.resultFiles.required}")
    private List<MultipartFile> resultFiles;

    public UUID getExamId() {
        return examId;
    }

    public void setExamId(UUID examId) {
        this.examId = examId;
    }

    public List<MultipartFile> getResultFiles() {
        return resultFiles;
    }

    public void setResultFiles(List<MultipartFile> resultFiles) {
        this.resultFiles = resultFiles;
    }
}
