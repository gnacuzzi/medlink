package ar.edu.itba.paw.model.dto;

import java.util.List;
import java.util.UUID;

import ar.edu.itba.paw.model.File;

public record CreateExamRequestDto(
        // TODO: setear appointment
        // UUID appointmentId,
        UUID patientId,
        UUID medicId,
        String description,
        String type,
        List<File> orderFiles) {
}
