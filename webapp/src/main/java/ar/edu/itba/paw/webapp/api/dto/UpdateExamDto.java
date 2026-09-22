package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

public class UpdateExamDto {

    private static final String UUID_PATTERN =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    @Pattern(regexp = "(?i)PENDING_PATIENT|PENDING_DOCTOR|RESULTS_AVAILABLE|COMPLETED",
            message = "Invalid exam status")
    private String status;
    private List<@Pattern(regexp = UUID_PATTERN, message = "Invalid file id") String> resultFileIds;
    @Size(max = 2000)
    private String resultComment;

    @AssertTrue(message = "At least one field is required")
    public boolean isAnyFieldPresent() {
        return status != null || resultFileIds != null || resultComment != null;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public List<String> getResultFileIds() {
        return resultFileIds;
    }

    public void setResultFileIds(final List<String> resultFileIds) {
        this.resultFileIds = resultFileIds;
    }

    public String getResultComment() {
        return resultComment;
    }

    public void setResultComment(final String resultComment) {
        this.resultComment = resultComment;
    }
}
