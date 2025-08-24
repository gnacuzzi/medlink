package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.PreviousExam;

import java.util.List;
import java.util.UUID;

public interface PreviousExamService {
    PreviousExam findById(UUID id);

    List<PreviousExam> findByPatientId(UUID patientId);

    List<PreviousExam> findByType(String type);

    List<PreviousExam> findAll();

    PreviousExam create(UUID patientId, String type, String description, byte[] file);

    PreviousExam update(PreviousExam previousExam);

    void delete(UUID id);
}
