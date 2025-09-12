package ar.edu.itba.paw.services;

import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.ExamDto;
import ar.edu.itba.paw.model.dto.UserDto;
import ar.edu.itba.paw.model.dto.MedicDto;

public class MapperService {
    public static ExamDto buildExamDto(Exam exam) {
        MedicDto medicDto = buildMedicDto(exam.getMedic());
        return new ExamDto(exam.getId(), exam.getPatient(), medicDto,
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

    public static MedicDto buildMedicDto(Medic medic) {
        return new MedicDto(medic.getId(), medic.getIdNumber(), medic.getFirstName(),
                medic.getLastName(), medic.getDateOfBirth(), medic.getEmail(),
                medic.getMobile(), medic.getLicenseNumber(), medic.getSpecialty());
    }
}
