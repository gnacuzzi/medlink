package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.UserDto;
import ar.edu.itba.paw.model.dto.CreateFullMedicRequestDto;
import ar.edu.itba.paw.model.dto.CreateMedicRequestDto;
import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.MedicDto;
import ar.edu.itba.paw.model.dto.UpdateMedicRequestDto;
import ar.edu.itba.paw.model.dto.UpdateUserRequestDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MedicServiceImpl implements MedicService {
    private final MedicDao medicDao;
    private final UserService userService;

    @Autowired
    public MedicServiceImpl(final MedicDao medicDao, final UserService userService) {
        this.medicDao = medicDao;
        this.userService = userService;
    }

    @Override
    public MedicDto findById(final UUID id) {
        Medic medic = medicDao.findById(id);
        if (medic == null)
            return null;
        return buildMedicDto(medic);
    }

    @Override
    public MedicDto findByUserId(final UUID userId) {
        Medic medic = medicDao.findByUserId(userId);
        if (medic == null)
            return null;
        return buildMedicDto(medic);
    }

    @Override
    public MedicDto findByLicenseNumber(final String licenseNumber) {
        Medic medic = medicDao.findByLicenseNumber(licenseNumber);
        if (medic == null)
            return null;
        return buildMedicDto(medic);
    }

    @Override
    public List<MedicDto> findBySpecialty(final String specialty) {
        List<Medic> medics = medicDao.findBySpecialty(specialty);
        return medics.stream()
                .map(this::buildMedicDto)
                .toList();
    }

    @Override
    public List<MedicDto> findAll(String specialty, String licenseNumber) {
        List<Medic> medics = medicDao.findAll(specialty, licenseNumber);
        return medics.stream()
                .map(this::buildMedicDto)
                .toList();
    }

    @Override
    public MedicDto create(final CreateMedicRequestDto createMedicRequestDto) {
        User user = buildUserFromDto(userService.findById(createMedicRequestDto.getUserId()));
        if (user == null) {
            throw new IllegalArgumentException(
                    "User with id " + createMedicRequestDto.getUserId() + " does not exist");
        }

        if (medicDao.findByUserId(user.getId()) != null) {
            throw new IllegalArgumentException(
                    "Medic with user id " + createMedicRequestDto.getUserId() + " already exists");
        }

        Medic medic = new Medic(user, createMedicRequestDto.getLicenseNumber(), createMedicRequestDto.getSpecialty());
        return buildMedicDto(medicDao.create(medic));
    }

    @Override
    public MedicDto update(final UUID id, final UpdateMedicRequestDto updateMedicRequestDto) {
        Medic medic = medicDao.findById(id);
        medic.setLicenseNumber(updateMedicRequestDto.getLicenseNumber());
        medic.setSpecialty(updateMedicRequestDto.getSpecialty());
        return buildMedicDto(medicDao.update(medic));
    }

    @Override
    public void delete(final UUID id) {
        medicDao.delete(id);
    }

    @Override
    public MedicDto createOrUpdateMedic(final CreateFullMedicRequestDto createFullMedicRequestDto) {

        /*
         * If medic exists, update medic and user
         * If medic does not exist,
         * - Check if user with same ID number exists
         * - If user exists, update user and create new medic, linking to existing user
         * - If user does not exist, create both user and medic
         */

        List<Medic> existingMedics = medicDao.findAll(null, createFullMedicRequestDto.getLicenseNumber());
        Medic existingMedic = existingMedics.isEmpty() ? null : existingMedics.get(0);
        if (existingMedic != null) {
            UpdateUserRequestDto updateUserRequestDto = new UpdateUserRequestDto(
                    createFullMedicRequestDto.getFirstName(),
                    createFullMedicRequestDto.getLastName(),
                    createFullMedicRequestDto.getDateOfBirth(),
                    createFullMedicRequestDto.getEmail(),
                    createFullMedicRequestDto.getMobile());
            List<UserDto> users = userService.findAll(null, existingMedic.getUser().getIdNumber());
            if (users.isEmpty()) {
                throw new IllegalStateException(
                        "User not found for existing medic with idNumber: " + existingMedic.getUser().getIdNumber());
            }
            UUID userId = users.get(0).getId();
            userService.update(userId, updateUserRequestDto);

            existingMedic.setSpecialty(createFullMedicRequestDto.getSpecialty());
            medicDao.update(existingMedic);
            return buildMedicDto(existingMedic);
        } else {
            final List<UserDto> existingUsers = userService.findAll(null, createFullMedicRequestDto.getIdNumber());
            final UserDto existingUser = existingUsers.isEmpty() ? null : existingUsers.get(0);
            if (existingUser == null) {
                CreateUserRequestDto createUserRequestDto = new CreateUserRequestDto(
                        createFullMedicRequestDto.getIdNumber(),
                        createFullMedicRequestDto.getFirstName(),
                        createFullMedicRequestDto.getLastName(),
                        createFullMedicRequestDto.getDateOfBirth(),
                        createFullMedicRequestDto.getEmail(),
                        createFullMedicRequestDto.getMobile());
                UserDto newUser = userService.create(createUserRequestDto);
                Medic newMedic = new Medic(buildUserFromDto(newUser), createFullMedicRequestDto.getLicenseNumber(),
                        createFullMedicRequestDto.getSpecialty());
                return buildMedicDto(medicDao.create(newMedic));
            } else {
                UpdateUserRequestDto updateUserRequestDto = new UpdateUserRequestDto(
                        createFullMedicRequestDto.getFirstName(),
                        createFullMedicRequestDto.getLastName(),
                        createFullMedicRequestDto.getDateOfBirth(),
                        createFullMedicRequestDto.getEmail(),
                        createFullMedicRequestDto.getMobile());
                userService.update(existingUser.getId(), updateUserRequestDto);
                Medic newMedic = new Medic(buildUserFromDto(existingUser), createFullMedicRequestDto.getLicenseNumber(),
                        createFullMedicRequestDto.getSpecialty());
                return buildMedicDto(medicDao.create(newMedic));
            }
        }
    }

    private MedicDto buildMedicDto(Medic medic) {
        final User user = medic.getUser();
        return new MedicDto(
                medic.getId(), user.getIdNumber(), user.getFirstName(), user.getLastName(), user.getDateOfBirth(),
                user.getEmail(), user.getMobile(), medic.getLicenseNumber(), medic.getSpecialty());
    }

    // TODO: cuando mueva los mappers, usarlos de ahí
    private User buildUserFromDto(UserDto userDto) {
        if (userDto == null)
            return null;
        User user = new User(userDto.getIdNumber(), userDto.getFirstName(), userDto.getLastName(),
                userDto.getDateOfBirth(), userDto.getEmail(), userDto.getMobile(), null);
        user.setId(userDto.getId());
        return user;
    }
}
