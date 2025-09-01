package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PrescriptionDao;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.dto.PrescriptionRow;
import ar.edu.itba.paw.model.dto.PatientDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionDao prescriptionDao;
    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final MedicService medicService;

    @Autowired
    public PrescriptionServiceImpl(final PrescriptionDao prescriptionDao, final AppointmentService appointmentService,
            final PatientService patientService, final MedicService medicService) {
        this.prescriptionDao = prescriptionDao;
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.medicService = medicService;
    }

    @Override
    public Prescription findById(UUID id) {
        PrescriptionRow row = prescriptionDao.findById(id);
        if (row == null)
            return null;
        return buildPrescriptionFromRow(row);
    }

    @Override
    public List<Prescription> findByAppointment(Appointment appointment) {
        List<PrescriptionRow> rows = prescriptionDao.findByAppointment(appointment);
        return rows.stream()
                .map(this::buildPrescriptionFromRow)
                .toList();
    }

    @Override
    public List<Prescription> findByIsBought(boolean isBought) {
        List<PrescriptionRow> rows = prescriptionDao.findByIsBought(isBought);
        return rows.stream()
                .map(this::buildPrescriptionFromRow)
                .toList();
    }

    @Override
    public List<Prescription> findAll() {
        List<PrescriptionRow> rows = prescriptionDao.findAll();
        return rows.stream()
                .map(this::buildPrescriptionFromRow)
                .toList();
    }

    @Override
    public Prescription create(final Appointment appointment, final String frequency, final String description,
            final byte[] prescriptionFile) {
        PrescriptionRow row = prescriptionDao.create(appointment, frequency, description, prescriptionFile);
        return buildPrescriptionFromRow(row);
    }

    @Override
    public Prescription update(final Prescription prescription) {
        // Convert Prescription to PrescriptionRow for update
        PrescriptionRow row = new PrescriptionRow();
        row.setId(prescription.getId());
        row.setPatientId(prescription.getPatient() != null ? prescription.getPatient().getId() : null);
        row.setMedicId(prescription.getMedic() != null ? prescription.getMedic().getId() : null);
        row.setAppointmentId(prescription.getAppointment() != null ? prescription.getAppointment().getId() : null);
        row.setFrequency(prescription.getFrequency());
        row.setDescription(prescription.getDescription());
        // row.setPrescriptionFile(prescription.getPrescriptionFile());
        row.setBought(prescription.isBought());
        row.setCreatedAt(prescription.getCreatedAt());
        row.setUpdatedAt(prescription.getUpdatedAt());

        PrescriptionRow updatedRow = prescriptionDao.update(row);
        return buildPrescriptionFromRow(updatedRow);
    }

    @Override
    public void delete(final UUID id) {
        prescriptionDao.delete(id);
    }

    private Prescription buildPrescriptionFromRow(PrescriptionRow row) {
        Appointment appointment = null;
        if (row.getAppointmentId() != null) {
            appointment = appointmentService.findById(row.getAppointmentId());
            if (appointment == null) {
                throw new IllegalStateException("Appointment not found for prescription: " + row.getId());
            }
        }

        PatientDto patientDto = patientService.findById(row.getPatientId());
        if (patientDto == null) {
            throw new IllegalStateException("Patient not found for prescription: " + row.getId());
        }
        Patient patient = convertPatientDtoToPatient(patientDto);

        // Medic medic = medicService.findById(row.getMedicId());
        // TODO: implement
        Medic medic = new Medic();
        if (medic == null) {
            throw new IllegalStateException("Medic not found for prescription: " + row.getId());
        }

        // TODO: implement
        // Prescription prescription = new Prescription(patient, medic, appointment,
        // row.getFrequency(),
        // row.getDescription(), row.getPrescriptionFile());
        Prescription prescription = new Prescription();
        prescription.setId(row.getId());
        prescription.setBought(row.isBought());
        prescription.setCreatedAt(row.getCreatedAt());
        prescription.setUpdatedAt(row.getUpdatedAt());
        return prescription;
    }

    // Temporary method to convert PatientDto to Patient - should be refactored
    // later
    private Patient convertPatientDtoToPatient(PatientDto patientDto) {
        if (patientDto == null)
            return null;
        Patient patient = new Patient(null, patientDto.getCoverageName(),
                patientDto.getCoveragePlan(), patientDto.getAffiliateNumber());
        patient.setId(patientDto.getId());
        return patient;
    }
}
