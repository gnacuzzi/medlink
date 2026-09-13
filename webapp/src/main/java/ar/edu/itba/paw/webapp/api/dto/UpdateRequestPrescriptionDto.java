package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

public class UpdateRequestPrescriptionDto {

    private static final String UUID_PATTERN =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    @NotBlank
    @Pattern(regexp = "(?i)APPROVED|REJECTED", message = "Status must be APPROVED or REJECTED")
    private String status;

    @Size(max = 255)
    private String description;
    @Size(max = 255)
    private String frequency;
    private String doctorNotes;
    private List<@Pattern(regexp = UUID_PATTERN, message = "Invalid file id") String> fileIds;

    @AssertTrue(message = "Description and frequency are required for approval; doctor notes are required for rejection")
    public boolean isPayloadValid() {
        return (isApproval() && hasApprovalPayload()) || (isRejection() && hasRejectionPayload());
    }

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
