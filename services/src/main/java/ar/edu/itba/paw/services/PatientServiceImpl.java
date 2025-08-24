package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.PatientRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PatientServiceImpl implements PatientService {
    private final PatientDao patientDao;
    private final UserService userService;

    @Autowired
    public PatientServiceImpl(final PatientDao patientDao, final UserService userService) {
        this.patientDao = patientDao;
        this.userService = userService;
    }

    @Override
    public Patient findById(final UUID id) {
        PatientRow row = patientDao.findById(id);
        if (row == null) return null;
        return buildPatientFromRow(row);
    }

    @Override
    public Patient findByUserId(final UUID userId) {
        PatientRow row = patientDao.findByUserId(userId);
        if (row == null) return null;
        return buildPatientFromRow(row);
    }

    @Override
    public Patient findByAfiliateNumber(final String afiliateNumber) {
        PatientRow row = patientDao.findByAfiliateNumber(afiliateNumber);
        return buildPatientFromRow(row);
    }

    @Override
    public List<Patient> findByCoverageName(final String coverageName) {
        List<PatientRow> rows = patientDao.findByCoverageName(coverageName);
        return rows.stream()
                .map(this::buildPatientFromRow)
                .toList();
    }

    @Override
    public List<Patient> findAll() {
        List<PatientRow> rows = patientDao.findAll();
        return rows.stream()
                .map(this::buildPatientFromRow)
                .toList();
    }

    @Override
    public Patient create(final UUID userId, final String coverageName, final String coveragePlan,
            final String afiliateNumber) {
        PatientRow row = patientDao.create(userId, coverageName, coveragePlan, afiliateNumber);
        return buildPatientFromRow(row);
    }

    @Override
    public Patient update(final Patient patient) {
        // Convert Patient to PatientRow for update
        PatientRow row = new PatientRow();
        row.setId(patient.getId());
        row.setUserId(patient.getUser().getId());
        row.setCoverageName(patient.getCoverageName());
        row.setCoveragePlan(patient.getCoveragePlan());
        row.setAfiliateNumber(patient.getAfiliateNumber());
        row.setCreatedAt(patient.getCreatedAt());
        row.setUpdatedAt(patient.getUpdatedAt());
        
        PatientRow updatedRow = patientDao.update(row);
        return buildPatientFromRow(updatedRow);
    }

    @Override
    public void delete(final UUID id) {
        patientDao.delete(id);
    }

    private Patient buildPatientFromRow(PatientRow row) {
        User user = userService.findById(row.getUserId());
        if (user == null) {
            throw new IllegalStateException("User not found for patient: " + row.getId());
        }
        
        Patient patient = new Patient(user, row.getCoverageName(), row.getCoveragePlan(), row.getAfiliateNumber());
        patient.setId(row.getId());
        patient.setCreatedAt(row.getCreatedAt());
        patient.setUpdatedAt(row.getUpdatedAt());
        return patient;
    }
}
