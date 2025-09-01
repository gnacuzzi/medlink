package ar.edu.itba.paw.services;

import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.ExamDto;
import ar.edu.itba.paw.model.dto.UserDto;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.model.dto.MedicDto;

public class MapperService {
    public static ExamDto buildExamDto(Exam exam) {
        PatientDto patientDto = buildPatientDto(exam.getPatient());
        MedicDto medicDto = buildMedicDto(exam.getMedic());
        return new ExamDto(exam.getId(), patientDto, medicDto,
                exam.getDescription(), exam.getType(), exam.getOrderFiles(), exam.getResultFiles(),
                exam.getCreatedAt(), exam.getUpdatedAt());
    }

    public static User buildUserFromDto(UserDto userDto) {
        if (userDto == null)
            return null;
        User user = new User(userDto.getIdNumber(), userDto.getFirstName(), userDto.getLastName(),
                userDto.getDateOfBirth(), userDto.getEmail(), userDto.getMobile(), null);
        user.setId(userDto.getId());
        return user;
    }

    public static PatientDto buildPatientDto(Patient patient) {
        return new PatientDto(patient.getId(), patient.getUser().getIdNumber(), patient.getUser().getFirstName(),
                patient.getUser().getLastName(), patient.getUser().getDateOfBirth(), patient.getUser().getEmail(),
                patient.getUser().getMobile(), patient.getCoverageName(), patient.getCoveragePlan(),
                patient.getAffiliateNumber());
    }

    public static MedicDto buildMedicDto(Medic medic) {
        return new MedicDto(medic.getId(), medic.getUser().getIdNumber(), medic.getUser().getFirstName(),
                medic.getUser().getLastName(), medic.getUser().getDateOfBirth(), medic.getUser().getEmail(),
                medic.getUser().getMobile(), medic.getLicenseNumber(), medic.getSpecialty());
    }
}
