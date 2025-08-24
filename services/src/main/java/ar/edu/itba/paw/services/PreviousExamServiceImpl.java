package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PreviousExamDao;
import ar.edu.itba.paw.interfaces.PreviousExamService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.PreviousExam;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.dto.PreviousExamRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PreviousExamServiceImpl implements PreviousExamService {

    private final PreviousExamDao previousExamDao;
    private final PatientService patientService;

    @Autowired
    public PreviousExamServiceImpl(final PreviousExamDao previousExamDao, final PatientService patientService) {
        this.previousExamDao = previousExamDao;
        this.patientService = patientService;
    }

    @Override
    public PreviousExam findById(UUID id) {
        PreviousExamRow row = previousExamDao.findById(id);
        if (row == null)
            return null;
        return buildPreviousExamFromRow(row);
    }

    @Override
    public List<PreviousExam> findByPatientId(UUID patientId) {
        List<PreviousExamRow> rows = previousExamDao.findByPatientId(patientId);
        return rows.stream()
                .map(this::buildPreviousExamFromRow)
                .toList();
    }

    @Override
    public List<PreviousExam> findByType(String type) {
        List<PreviousExamRow> rows = previousExamDao.findByType(type);
        return rows.stream()
                .map(this::buildPreviousExamFromRow)
                .toList();
    }

    @Override
    public List<PreviousExam> findAll() {
        List<PreviousExamRow> rows = previousExamDao.findAll();
        return rows.stream()
                .map(this::buildPreviousExamFromRow)
                .toList();
    }

    @Override
    public PreviousExam create(UUID patientId, String type, String description, byte[] file) {
        PreviousExamRow row = previousExamDao.create(patientId, type, description, file);
        return buildPreviousExamFromRow(row);
    }

    @Override
    public PreviousExam update(PreviousExam previousExam) {
        // Convert PreviousExam to PreviousExamRow for update
        PreviousExamRow row = new PreviousExamRow();
        row.setId(previousExam.getId());
        row.setPatientId(previousExam.getPatient().getId());
        row.setType(previousExam.getType());
        row.setDescription(previousExam.getDescription());
        row.setFile(previousExam.getFile());
        row.setCreatedAt(previousExam.getCreatedAt());
        row.setUpdatedAt(previousExam.getUpdatedAt());

        PreviousExamRow updatedRow = previousExamDao.update(row);
        return buildPreviousExamFromRow(updatedRow);
    }

    @Override
    public void delete(UUID id) {
        previousExamDao.delete(id);
    }

    private PreviousExam buildPreviousExamFromRow(PreviousExamRow row) {
        Patient patient = patientService.findById(row.getPatientId());
        if (patient == null) {
            throw new IllegalStateException("Patient not found for previous exam: " + row.getId());
        }

        PreviousExam previousExam = new PreviousExam(patient, row.getType(), row.getDescription(), row.getFile());
        previousExam.setId(row.getId());
        previousExam.setCreatedAt(row.getCreatedAt());
        previousExam.setUpdatedAt(row.getUpdatedAt());
        return previousExam;
    }
}
