package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotBlank;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public class ExamResultForm {
    @NotBlank(message = "{examResultForm.examId.required}")
    private UUID examId;

    @NotBlank(message = "{examResultForm.resultFiles.required}")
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
