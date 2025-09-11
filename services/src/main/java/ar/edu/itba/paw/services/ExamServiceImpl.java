package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.dto.CreateExamRequestDto;
import ar.edu.itba.paw.model.dto.ExamDto;
import ar.edu.itba.paw.model.dto.PaginatedResult;
import ar.edu.itba.paw.model.dto.UpdateExamRequestDto;
import ar.edu.itba.paw.model.exceptions.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    @Override
    public ExamDto findById(UUID id) {
        Exam row = examDao.findById(id);
        if (row == null)
            return null;
        return MapperService.buildExamDto(row);
    }

    @Override
    public List<ExamDto> findAll(UUID appointmentId, UUID patientId, String type) {

        if (appointmentId != null && patientId != null) {
            LOGGER.error("Appointment id and patient id cannot be provided together");
            throw new InvalidParameterException("Appointment id and patient id cannot be provided together");
        }

        List<Exam> rows = examDao.findAll(appointmentId, patientId, type);
        return rows.stream()
                .map(MapperService::buildExamDto)
                .toList();
    }

    @Override
    public PaginatedResult<ExamDto> findAllPaginated(UUID appointmentId, UUID patientId, String type, 
            int page, int pageSize) {
        
        if (appointmentId != null && patientId != null) {
            throw new InvalidParameterException("Appointment id and patient id cannot be provided together");
        }

        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }

        PaginatedResult<Exam> paginatedExams = examDao.findAllPaginated(appointmentId, patientId, type, page, pageSize);
        
        List<ExamDto> examDtos = paginatedExams.getItems().stream()
                .map(MapperService::buildExamDto)
                .toList();

        return new PaginatedResult<>(examDtos, paginatedExams.getTotalItems(), 
                paginatedExams.getPageSize(), paginatedExams.getCurrentPage(), 
                paginatedExams.getTotalPages());
    }

    @Override
    public ExamDto create(final CreateExamRequestDto createExamRequestDto) {
        // TODO: validar que si pasa appointment, no se pase patientId ni medicId

        Exam exam = new Exam();
        exam.setPatient(new Patient(createExamRequestDto.getPatientId()));
        exam.setMedic(new Medic(createExamRequestDto.getMedicId()));
        exam.setDescription(createExamRequestDto.getDescription());
        exam.setType(createExamRequestDto.getType());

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

        for (File orderFile : createExamRequestDto.getOrderFiles()) {
            File file = fileService.create(orderFolderId, orderFile);
            if (file == null) {
                LOGGER.error("Failed to create order file for exam creation");
                throw new InvalidParameterException("Failed to create order file");
            }
        }

        Exam createdExam = examDao.create(exam, orderFolderId, resultFolderId);

        String patientEmail = null;
        if (createdExam != null && createdExam.getPatient() != null) {
            patientEmail = createdExam.getPatient().getUser().getEmail();

        }
        if (patientEmail != null) {
            emailService.sendExamRequestEmail(patientEmail, createdExam);
        }



        return MapperService.buildExamDto(createdExam);
    }

    @Override
    public ExamDto update(UUID id, final UpdateExamRequestDto updateExamRequestDto) {
        Exam exam = examDao.findById(id);
        if (exam == null) {
            LOGGER.error("Exam not found with id: {}", id);
            throw new ExamNotFoundException("Exam not found with id: " + id.toString());
        }
        exam.setDescription(updateExamRequestDto.getDescription());
        exam.setType(updateExamRequestDto.getType());
        return MapperService.buildExamDto(examDao.update(id, exam));
    }

    @Override
    public void delete(final UUID id) {
        examDao.delete(id);
    }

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
            doctorEmail = exam.getMedic().getUser().getEmail();
            if (doctorEmail != null) {
                emailService.sendExamUploadedEmail(doctorEmail, exam);
            }
        }



    }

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
