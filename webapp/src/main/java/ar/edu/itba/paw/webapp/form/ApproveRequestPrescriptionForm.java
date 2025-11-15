package ar.edu.itba.paw.webapp.form;

import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

import ar.edu.itba.paw.webapp.constraints.NotEmptyFiles;

public class ApproveRequestPrescriptionForm {

    private UUID requestId;

    @NotBlank(message = "{examForm.description.required}")
    private String description;

    @NotBlank(message = "{frequency.required}")
    @Size(max = 255, message = "{frequency.size}")
    private String frequency;

    private String doctorNotes;

    @NotEmptyFiles(message = "{prescriptionFiles.required}")
    private List<MultipartFile> prescriptionFiles;

    public UUID getRequestId() {
        return requestId;
    }

    public void setRequestId(UUID requestId) {
        this.requestId = requestId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }

    public List<MultipartFile> getPrescriptionFiles() {
        return prescriptionFiles;
    }

    public void setPrescriptionFiles(List<MultipartFile> prescriptionFiles) {
        this.prescriptionFiles = prescriptionFiles;
    }
}
