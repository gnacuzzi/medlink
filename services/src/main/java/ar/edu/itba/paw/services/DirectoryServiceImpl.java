package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.DirectoryService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.MedicFilter;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DirectoryServiceImpl implements DirectoryService {
    private final MedicService medicService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    public DirectoryServiceImpl(final MedicService medicService, final PatientService patientService,
                                final AppointmentService appointmentService) {
        this.medicService = medicService;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResult<Medic> findMedics(final MedicFilter filter) {
        if (filter.getPatientId() == null) {
            return medicService.findAll(filter);
        }
        return appointmentService.findMedicsByPatient(filter.getPatientId(), filter.getSpecialty(),
                filter.getLicenseNumber(), filter.getPage(), filter.getPageSize());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResult<Patient> findPatients(final PatientFilter filter) {
        if (filter.getMedicId() == null) {
            return patientService.findAll(filter);
        }
        return appointmentService.findPatientsByMedic(filter.getMedicId(), filter.getName(),
                filter.getAffiliateNumber(), filter.getIdNumber(), filter.getCoverageName(), null,
                filter.getPage(), filter.getPageSize());
    }
}
