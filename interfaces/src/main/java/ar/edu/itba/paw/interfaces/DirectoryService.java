package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.MedicFilter;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientFilter;

public interface DirectoryService {
    PaginatedResult<Medic> findMedics(MedicFilter filter);

    PaginatedResult<Patient> findPatients(PatientFilter filter);
}
