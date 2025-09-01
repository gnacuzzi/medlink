package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.MedicOfficeLocationService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.MedicOfficeLocation;
import ar.edu.itba.paw.model.dto.AppointmentRow;
import ar.edu.itba.paw.model.dto.PatientDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentDao appointmentDao;
    private final MedicService medicService;
    private final PatientService patientService;
    private final MedicOfficeLocationService medicOfficeLocationService;

    @Autowired
    public AppointmentServiceImpl(final AppointmentDao appointmentDao,
            final MedicService medicService,
            final PatientService patientService,
            final MedicOfficeLocationService medicOfficeLocationService) {
        this.appointmentDao = appointmentDao;
        this.medicService = medicService;
        this.patientService = patientService;
        this.medicOfficeLocationService = medicOfficeLocationService;
    }

    @Override
    public Appointment findById(UUID id) {
        AppointmentRow row = appointmentDao.findById(id);
        if (row == null)
            return null;

        return buildAppointmentFromRow(row);
    }

    @Override
    public List<Appointment> findByMedic(Medic medic) {
        List<AppointmentRow> rows = appointmentDao.findByMedic(medic);
        return rows.stream()
                .map(this::buildAppointmentFromRow)
                .toList();
    }

    @Override
    public List<Appointment> findByPatient(Patient patient) {
        List<AppointmentRow> rows = appointmentDao.findByPatient(patient);
        return rows.stream()
                .map(this::buildAppointmentFromRow)
                .toList();
    }

    @Override
    public List<Appointment> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<AppointmentRow> rows = appointmentDao.findByDateRange(startDate, endDate);
        return rows.stream()
                .map(this::buildAppointmentFromRow)
                .toList();
    }

    @Override
    public List<Appointment> findByMedicAndDateRange(Medic medic, LocalDateTime startDate, LocalDateTime endDate) {
        List<AppointmentRow> rows = appointmentDao.findByMedicAndDateRange(medic, startDate, endDate);
        return rows.stream()
                .map(this::buildAppointmentFromRow)
                .toList();
    }

    @Override
    public List<Appointment> findAll() {
        List<AppointmentRow> rows = appointmentDao.findAll();
        return rows.stream()
                .map(this::buildAppointmentFromRow)
                .toList();
    }

    @Override
    public Appointment create(final Medic medic, final Patient patient, final LocalDateTime appointmentAt,
            final String reason) {
        AppointmentRow row = appointmentDao.create(medic, patient, appointmentAt, reason);
        return buildAppointmentFromRow(row);
    }

    @Override
    public Appointment update(final Appointment appointment) {
        // Convert Appointment to AppointmentRow for update
        AppointmentRow row = new AppointmentRow();
        row.setId(appointment.getId());
        row.setMedicId(appointment.getMedic().getId());
        row.setPatientId(appointment.getPatient().getId());
        if (appointment.getOfficeLocation() != null) {
            row.setOfficeLocationId(appointment.getOfficeLocation().getId());
        }
        row.setAppointmentAt(appointment.getAppointmentAt());
        row.setReason(appointment.getReason());
        row.setCreatedAt(appointment.getCreatedAt());
        row.setUpdatedAt(appointment.getUpdatedAt());

        AppointmentRow updatedRow = appointmentDao.update(row);
        return buildAppointmentFromRow(updatedRow);
    }

    @Override
    public void delete(final UUID id) {
        appointmentDao.delete(id);
    }

    // Helper method to build Appointment from AppointmentRow
    private Appointment buildAppointmentFromRow(AppointmentRow row) {
        // TODO: implement

        // Get complete objects using services
        // Medic medic = medicService.findById(row.getMedicId());
        // PatientDto patientDto = patientService.findById(row.getPatientId());
        // Patient patient = convertPatientDtoToPatient(patientDto);
        // MedicOfficeLocation officeLocation = null;
        // if (row.getOfficeLocationId() != null) {
        // officeLocation =
        // medicOfficeLocationService.findById(row.getOfficeLocationId());
        // }

        // Create and return complete Appointment
        // Appointment appointment = new Appointment();
        // appointment.setId(row.getId());
        // appointment.setMedic(medic);
        // appointment.setPatient(patient);
        // appointment.setOfficeLocation(officeLocation);
        // appointment.setAppointmentAt(row.getAppointmentAt());
        // appointment.setReason(row.getReason());
        // appointment.setCreatedAt(row.getCreatedAt());
        // appointment.setUpdatedAt(row.getUpdatedAt());

        return new Appointment();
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
