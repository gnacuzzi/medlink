package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PatientMedicalCoverageDao;
import ar.edu.itba.paw.interfaces.PatientMedicalCoverageService;
import ar.edu.itba.paw.model.PatientMedicalCoverage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PatientMedicalCoverageServiceImpl implements PatientMedicalCoverageService {

    private final PatientMedicalCoverageDao patientMedicalCoverageDao;

    @Autowired
    public PatientMedicalCoverageServiceImpl(final PatientMedicalCoverageDao patientMedicalCoverageDao) {
        this.patientMedicalCoverageDao = patientMedicalCoverageDao;
    }

    @Override
    public PatientMedicalCoverage findById(UUID id) {
        return patientMedicalCoverageDao.findById(id);
    }

    @Override
    public PatientMedicalCoverage findByAfiliateNumber(String afiliateNumber) {
        return patientMedicalCoverageDao.findByAfiliateNumber(afiliateNumber);
    }

    @Override
    public List<PatientMedicalCoverage> findAll() {
        return patientMedicalCoverageDao.findAll();
    }

    @Override
    public PatientMedicalCoverage create(final String name, final String plan, final String afiliateNumber) {
        return patientMedicalCoverageDao.create(name, plan, afiliateNumber);
    }

    @Override
    public PatientMedicalCoverage update(final PatientMedicalCoverage coverage) {
        return patientMedicalCoverageDao.update(coverage);
    }

    @Override
    public void delete(final UUID id) {
        patientMedicalCoverageDao.delete(id);
    }
}
