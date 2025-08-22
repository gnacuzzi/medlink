package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Appointment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ExamServiceImpl implements ExamService {

    private final ExamDao examDao;

    @Autowired
    public ExamServiceImpl(final ExamDao examDao) {
        this.examDao = examDao;
    }

    @Override
    public Exam findById(UUID id) {
        return examDao.findById(id);
    }

    @Override
    public List<Exam> findByAppointment(Appointment appointment) {
        return examDao.findByAppointment(appointment);
    }

    @Override
    public List<Exam> findAll() {
        return examDao.findAll();
    }

    @Override
    public Exam create(final Appointment appointment, final String description, final byte[] orderFile) {
        return examDao.create(appointment, description, orderFile);
    }

    @Override
    public Exam update(final Exam exam) {
        return examDao.update(exam);
    }

    @Override
    public void delete(final UUID id) {
        examDao.delete(id);
    }
}
