package ar.edu.itba.paw.services;

import ar.edu.itba.paw.model.Exam;

import ar.edu.itba.paw.model.dto.ExamDto;


public class MapperService {
    public static ExamDto buildExamDto(Exam exam) {
        return new ExamDto(exam.getId(), exam.getPatient(), exam.getMedic(),
                exam.getDescription(), exam.getType(), exam.getOrderFiles(), exam.getResultFiles(),
                exam.getCreatedAt(), exam.getUpdatedAt());
    }


}
