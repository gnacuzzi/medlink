package ar.edu.itba.paw.webapp.api.dto;

import java.util.List;

public class UpdateExamDto {

    private String status;
    private List<String> resultFileIds;
    private String resultComment;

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
