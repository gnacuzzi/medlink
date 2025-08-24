package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.PreviousExamRow;

import java.util.List;
import java.util.UUID;

public interface PreviousExamDao {
    PreviousExamRow findById(UUID id);

    List<PreviousExamRow> findByPatientId(UUID patientId);

    List<PreviousExamRow> findByType(String type);

    List<PreviousExamRow> findAll();

    PreviousExamRow create(UUID patientId, String type, String description, byte[] file);

    PreviousExamRow update(PreviousExamRow previousExamRow);

    void delete(UUID id);
}
