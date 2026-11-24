package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.RequestPrescriptionStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class UpdateRequestPrescriptionCommand {

    private final UUID requestId;
    private final RequestPrescriptionStatus status;
    private final String description;
    private final String frequency;
    private final String doctorNotes;
    private final List<UUID> fileIds;

    public UpdateRequestPrescriptionCommand(final UUID requestId,
                                            final RequestPrescriptionStatus status,
                                            final String description,
                                            final String frequency,
                                            final String doctorNotes,
                                            final List<UUID> fileIds) {
        this.requestId = requestId;
        this.status = status;
        this.description = description;
        this.frequency = frequency;
        this.doctorNotes = doctorNotes;
        this.fileIds = fileIds == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(fileIds));
    }

    public UUID getRequestId() {
        return requestId;
    }

    public RequestPrescriptionStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public String getFrequency() {
        return frequency;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public List<UUID> getFileIds() {
        return fileIds;
    }
}
