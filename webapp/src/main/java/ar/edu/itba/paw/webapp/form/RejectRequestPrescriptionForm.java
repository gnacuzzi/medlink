package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.NotBlank;
import java.util.UUID;

public class RejectRequestPrescriptionForm {

    private UUID requestId;

    @NotBlank(message = "{doctorNotes.required}")
    private String doctorNotes;

    public UUID getRequestId() {
        return requestId;
    }

    public void setRequestId(UUID requestId) {
        this.requestId = requestId;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }
}
