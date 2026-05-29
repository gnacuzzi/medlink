package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

public class UpdateRequestPrescriptionDto {

    @NotNull
    private String status;

    private String description;
    private String frequency;
    private String doctorNotes;
    private List<String> fileIds;

    public String getStatus() {
        return status;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(final String frequency) {
        this.frequency = frequency;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(final String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }

    public List<String> getFileIds() {
        return fileIds;
    }

    public void setFileIds(final List<String> fileIds) {
        this.fileIds = fileIds;
    }

    public boolean isApproval() {
        return "APPROVED".equalsIgnoreCase(status);
    }

    public boolean isRejection() {
        return "REJECTED".equalsIgnoreCase(status);
    }

    public boolean hasApprovalPayload() {
        return isNotBlank(description) && isNotBlank(frequency);
    }

    public boolean hasRejectionPayload() {
        return isNotBlank(doctorNotes);
    }

    private boolean isNotBlank(final String value) {
        return value != null && !value.trim().isEmpty();
    }
}
