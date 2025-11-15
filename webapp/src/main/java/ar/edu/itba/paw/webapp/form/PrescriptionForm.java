package ar.edu.itba.paw.webapp.form;

import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

import ar.edu.itba.paw.webapp.constraints.NotEmptyFiles;

public class PrescriptionForm {

    private UUID appointmentId;

    private UUID medicId;

    private UUID patientId;

    @NotBlank(message = "{examForm.description.required}")
    private String description;

    @NotBlank(message = "{frequency.required}")
    @Size(max = 255, message = "{frequency.size}")
    private String frequency;

    @NotEmptyFiles(message = "{prescriptionFiles.required}")
    private List<MultipartFile> prescriptionFiles;

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public String getDescription() {
        return description;
    }

    public String getFrequency() {
        return frequency;
    }

    public List<MultipartFile> getPrescriptionFiles() {
        return prescriptionFiles;
    }

    public void setAppointmentId(UUID appointmentId) {
        this.appointmentId = appointmentId;
    }

    public void setMedicId(UUID medicId) {
        this.medicId = medicId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public void setPrescriptionFiles(List<MultipartFile> prescriptionFiles) {
        this.prescriptionFiles = prescriptionFiles;
    }
}
