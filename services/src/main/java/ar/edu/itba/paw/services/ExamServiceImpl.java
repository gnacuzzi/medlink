package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.dto.ExamRow;
import ar.edu.itba.paw.model.dto.PatientDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ExamServiceImpl implements ExamService {

    private final ExamDao examDao;
    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final MedicService medicService;

    @Autowired
    public ExamServiceImpl(final ExamDao examDao, final AppointmentService appointmentService,
            final PatientService patientService, final MedicService medicService) {
        this.examDao = examDao;
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.medicService = medicService;
    }

    @Override
    public Exam findById(UUID id) {
        ExamRow row = examDao.findById(id);
        if (row == null)
            return null;
        return buildExamFromRow(row);
    }

    @Override
    public List<Exam> findByAppointment(Appointment appointment) {
        List<ExamRow> rows = examDao.findByAppointment(appointment);
        return rows.stream()
                .map(this::buildExamFromRow)
                .toList();
    }

    @Override
    public List<Exam> findAll() {
        List<ExamRow> rows = examDao.findAll();
        return rows.stream()
                .map(this::buildExamFromRow)
                .toList();
    }

    @Override
    public Exam create(final Appointment appointment, final String description, final String type,
            final byte[] orderFile) {
        ExamRow row = examDao.create(appointment, description, type, orderFile);
        return buildExamFromRow(row);
    }

    @Override
    public Exam update(final Exam exam) {
        // Convert Exam to ExamRow for update
        ExamRow row = new ExamRow();
        row.setId(exam.getId());
        row.setAppointmentId(exam.getAppointment() != null ? exam.getAppointment().getId() : null);
        row.setPatientId(exam.getPatient() != null ? exam.getPatient().getId() : null);
        row.setMedicId(exam.getMedic() != null ? exam.getMedic().getId() : null);
        row.setDescription(exam.getDescription());
        row.setType(exam.getType());
        row.setOrderFile(exam.getOrderFile());
        row.setResultFile(exam.getResultFile());
        row.setCreatedAt(exam.getCreatedAt());
        row.setUpdatedAt(exam.getUpdatedAt());

        ExamRow updatedRow = examDao.update(row);
        return buildExamFromRow(updatedRow);
    }

    @Override
    public void delete(final UUID id) {
        examDao.delete(id);
    }
    
    @Override
    public Exam createWithoutAppointment(final UUID patientId, final UUID medicId, final String description, 
            final String type, final byte[] orderFile) {
        // Validate patient and medic exist
        PatientDto patientDto = patientService.findById(patientId);
        if (patientDto == null) {
            throw new IllegalArgumentException("Patient not found with id: " + patientId);
        }
        
        Medic medic = medicService.findById(medicId);
        if (medic == null) {
            throw new IllegalArgumentException("Medic not found with id: " + medicId);
        }
        
        ExamRow row = examDao.createWithoutAppointment(patientId, medicId, description, type, orderFile);
        return buildExamFromRow(row);
    }
    
    @Override
    public Exam uploadResult(final UUID examId, final byte[] resultFile) {
        // Find existing exam
        Exam exam = findById(examId);
        if (exam == null) {
            throw new IllegalArgumentException("Exam not found with id: " + examId);
        }
        
        // Validate file
        if (resultFile == null || resultFile.length == 0) {
            throw new IllegalArgumentException("Result file is required");
        }
        
        // Update exam with result file
        exam.setResultFile(resultFile);
        
        return update(exam);
    }
    
    @Override
    public List<Exam> findByPatientId(final UUID patientId) {
        List<ExamRow> rows = examDao.findByPatientId(patientId);
        return rows.stream()
                .map(this::buildExamFromRow)
                .toList();
    }

    private Exam buildExamFromRow(ExamRow row) {
        Appointment appointment = null;
        if (row.getAppointmentId() != null) {
            appointment = appointmentService.findById(row.getAppointmentId());
            if (appointment == null) {
                throw new IllegalStateException("Appointment not found for exam: " + row.getId());
            }
        }

        PatientDto patientDto = patientService.findById(row.getPatientId());
        if (patientDto == null) {
            throw new IllegalStateException("Patient not found for exam: " + row.getId());
        }
        Patient patient = convertPatientDtoToPatient(patientDto);

        Medic medic = medicService.findById(row.getMedicId());
        if (medic == null) {
            throw new IllegalStateException("Medic not found for exam: " + row.getId());
        }

        // Create exam with potentially null appointment
        Exam exam = new Exam(appointment, patient, medic, row.getDescription(), row.getType(), row.getOrderFile());
        exam.setId(row.getId());
        exam.setResultFile(row.getResultFile());
        exam.setCreatedAt(row.getCreatedAt());
        exam.setUpdatedAt(row.getUpdatedAt());
        return exam;
    }

    // Temporary method to convert PatientDto to Patient - should be refactored later
    private Patient convertPatientDtoToPatient(PatientDto patientDto) {
        if (patientDto == null) return null;
        Patient patient = new Patient(null, patientDto.getCoverageName(), 
                                    patientDto.getCoveragePlan(), patientDto.getAffiliateNumber());
        patient.setId(patientDto.getId());
        return patient;
    }
}
