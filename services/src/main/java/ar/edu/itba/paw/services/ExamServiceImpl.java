package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;

import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ExamServiceImpl implements ExamService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExamServiceImpl.class);

    private final ExamDao examDao;
    private final FileService fileService;
    private final EmailService emailService;

    @Autowired
    public ExamServiceImpl(final ExamDao examDao, final FileService fileService, final EmailService emailService) {
        this.examDao = examDao;
        this.fileService = fileService;
        this.emailService = emailService;
    }

    @Transactional(readOnly = true)
    @Override
    public Exam findById(UUID id) {
        return examDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Exam> findAll(UUID appointmentId, UUID patientId, String type) {

        if (appointmentId != null && patientId != null) {
            LOGGER.error("Appointment id and patient id cannot be provided together");
            throw new InvalidParameterException("Appointment id and patient id cannot be provided together");
        }

        return examDao.findAll(appointmentId, patientId, type);
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<Exam> findAllPaginated(UUID appointmentId, UUID patientId, String type, 
            int page, int pageSize, UUID medicId) {
        
        if (appointmentId != null && patientId != null) {
            throw new InvalidParameterException("Appointment id and patient id cannot be provided together");
        }

        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }

        return examDao.findAllPaginated(appointmentId, patientId, type, page, pageSize, medicId);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Exam> findPendingExamsByMedic(UUID medicId, int limit) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        
        // Get all exams for this medic and filter pending ones
        var examResult = examDao.findAllPaginated(null, null, null, 1, 1000, medicId);
        return examResult.getItems().stream()
                .filter(e -> e.getResultFiles() == null || e.getResultFiles().isEmpty())
                .limit(limit)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public long countPendingExamsByMedic(UUID medicId) {
        if (medicId == null) {
            throw new InvalidParameterException("Medic ID cannot be null");
        }
        
        var examResult = examDao.findAllPaginated(null, null, null, 1, 1000, medicId);
        return examResult.getItems().stream()
                .filter(e -> e.getResultFiles() == null || e.getResultFiles().isEmpty())
                .count();
    }

    @Transactional(readOnly = true)
    @Override
    public List<Exam> findPendingExamsByPatient(UUID patientId, int limit) {
        if (patientId == null) {
            throw new InvalidParameterException("Patient ID cannot be null");
        }
        
        // Get all exams for this patient and filter pending ones
        var examResult = examDao.findAllPaginated(null, patientId, null, 1, 1000, null);
        return examResult.getItems().stream()
                .filter(e -> e.getResultFiles() == null || e.getResultFiles().isEmpty())
                .limit(limit)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public long countPendingExamsByPatient(UUID patientId) {
        if (patientId == null) {
            throw new InvalidParameterException("Patient ID cannot be null");
        }
        
        // Get all exams for this patient and count pending ones
        var examResult = examDao.findAllPaginated(null, patientId, null, 1, 1000, null);
        return examResult.getItems().stream()
                .filter(e -> e.getResultFiles() == null || e.getResultFiles().isEmpty())
                .count();
    }

    @Transactional(readOnly = true)
    @Override
    public long countUniqueMedicsByPatient(UUID patientId) {
        if (patientId == null) {
            throw new InvalidParameterException("Patient ID cannot be null");
        }
        
        // Get all exams for this patient and count unique medics
        var examResult = examDao.findAllPaginated(null, patientId, null, 1, 1000, null);
        return examResult.getItems().stream()
                .map(e -> e.getMedic().getId())
                .distinct()
                .count();
    }

    @Transactional
    @Override
    public Exam create(final UUID patientId, UUID medicId, String description, String type, List<File> orderFiles){
        // TODO: validar que si pasa appointment, no se pase patientId ni medicId

        Exam exam = new Exam();
        exam.setPatient(new Patient(patientId));
        exam.setMedic(new Medic(medicId));
        exam.setDescription(description);
        exam.setType(type);

        UUID orderFolderId = fileService.createFolder();
        if (orderFolderId == null) {
            LOGGER.error("Failed to create order folder for exam creation");
            throw new InvalidParameterException("Failed to create order folder");
        }

        UUID resultFolderId = fileService.createFolder();
        if (resultFolderId == null) {
            LOGGER.error("Failed to create result folder for exam creation");
            throw new InvalidParameterException("Failed to create result folder");
        }

        for (File orderFile : orderFiles) {
            File file = fileService.create(orderFolderId, orderFile);
            if (file == null) {
                LOGGER.error("Failed to create order file for exam creation");
                throw new InvalidParameterException("Failed to create order file");
            }
        }

        Exam createdExam = examDao.create(exam, orderFolderId, resultFolderId);

        String patientEmail = null;
        String patientLocale = null;
        if (createdExam != null && createdExam.getPatient() != null) {
            patientEmail = createdExam.getPatient().getEmail();
            patientLocale = createdExam.getPatient().getUser().getLocale();
        }
        if (patientEmail != null) {
            emailService.sendExamRequestEmail(patientEmail, createdExam, patientLocale);
        }



        return createdExam;
    }

    @Transactional
    @Override
    public Exam update(UUID id, String description, String type, String resultResponse) {
        Exam exam = examDao.findById(id);
        if (exam == null) {
            LOGGER.error("Exam not found with id: {}", id);
            throw new ExamNotFoundException("Exam not found with id: " + id.toString());
        }
        if (description != null) {
            exam.setDescription(description);
        }
        if (type != null) {
            exam.setType(type);
        }
        if (resultResponse != null) {
            exam.setResultResponse(resultResponse);
        }
        Exam updatedExam = examDao.update(id, exam);
        
        // Si se actualizó el resultResponse, enviar email al paciente
        if (resultResponse != null && updatedExam != null && updatedExam.getPatient() != null) {
            String patientEmail = updatedExam.getPatient().getEmail();
            String patientLocale = updatedExam.getPatient().getUser().getLocale();
            if (patientEmail != null) {
                emailService.sendExamCommentAddedEmail(patientEmail, updatedExam, patientLocale);
            }
        }
        
        return updatedExam;
    }

    @Transactional
    @Override
    public void delete(final UUID id) {
        examDao.delete(id);
    }

    @Transactional
    @Override
    public void addResultFiles(UUID examId, List<File> resultFiles) {
        final UUID folderId = examDao.getResultsFolderId(examId);
        if (folderId == null) {
            LOGGER.error("Exam not found with id: {}", examId);
            throw new ExamNotFoundException("Exam not found with id: " + examId.toString());
        }
        fileService.create(folderId, resultFiles);


        Exam exam = examDao.findById(examId);
        String doctorEmail = null;
        if (exam != null && exam.getMedic() != null) {
            doctorEmail = exam.getMedic().getEmail();
            String doctorLocale = exam.getMedic().getUser().getLocale();
            if (doctorEmail != null) {
                emailService.sendExamUploadedEmail(doctorEmail, exam, doctorLocale);
            }
        }



    }

    @Transactional
    @Override
    public void removeResultFile(UUID examId, UUID fileId) {
        File file = fileService.findById(fileId);
        if (file == null) {
            LOGGER.error("File not found with id: {}", fileId);
            throw new FileNotFoundException("File not found with id: " + fileId.toString());
        }
        UUID folderId = file.getFolderId();
        if (folderId == null) {
            LOGGER.error("Folder id not found with file id: {}", fileId);
            throw new InvalidParameterException("Folder id not found with file id: " + fileId.toString());
        }
        if (!folderId.equals(examDao.getResultsFolderId(examId))) {
            LOGGER.error("Trying to remove file from wrong exam: {}", examId);
            throw new InvalidParameterException("Trying to remove file from wrong exam: " + examId.toString());
        }
        fileService.delete(fileId);
    }

}
