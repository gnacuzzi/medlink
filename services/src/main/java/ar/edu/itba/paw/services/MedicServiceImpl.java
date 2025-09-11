package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.*;
import ar.edu.itba.paw.model.exceptions.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MedicServiceImpl implements MedicService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MedicServiceImpl.class);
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
        return MapperService.buildMedicDto(medic);
    }

    @Override
    public List<MedicDto> findAll(UUID userId, String specialty, String licenseNumber) {
        List<Medic> medics = medicDao.findAll(userId, specialty, licenseNumber);
        return medics.stream()
                .map(MapperService::buildMedicDto)
                .toList();
    }

    @Override
    public PaginatedResult<MedicDto> findAllPaginated(UUID userId, String specialty, String licenseNumber, int page, int pageSize) {
        if(page < 1){
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 10;
        }
        PaginatedResult<Medic> paginateMedics = medicDao.findAllPaginated(userId, specialty, licenseNumber, page, pageSize);
        List<MedicDto> medicDtos = paginateMedics.getItems().stream()
                .map(MapperService::buildMedicDto)
                .toList();
        return new PaginatedResult<>(medicDtos, paginateMedics.getTotalItems(), paginateMedics.getPageSize(), paginateMedics.getCurrentPage(), paginateMedics.getTotalPages());
    }

    @Override
    public MedicDto create(final CreateMedicRequestDto createMedicRequestDto) {
        User user = MapperService.buildUserFromDto(userService.findById(createMedicRequestDto.getUserId()));
        if (user == null) {
            LOGGER.error("User with id {} does not exist", createMedicRequestDto.getUserId().toString());
            throw new UserNotFoundException(
                    "User with id " + createMedicRequestDto.getUserId().toString() + " does not exist");
        }

        if (!medicDao.findAll(user.getId(), null, null).isEmpty()) {
            LOGGER.error("Medic with user id {} already exists", createMedicRequestDto.getUserId().toString());
            throw new DuplicateEntityException(
                    "Medic with user id " + createMedicRequestDto.getUserId().toString() + " already exists");
        }

        Medic medic = new Medic(user, createMedicRequestDto.getLicenseNumber(), createMedicRequestDto.getSpecialty());
        return MapperService.buildMedicDto(medicDao.create(medic));
    }

    @Override
    public MedicDto update(final UUID id, final UpdateMedicRequestDto updateMedicRequestDto) {
        Medic medic = medicDao.findById(id);
        if (medic == null) {
            LOGGER.error("Medic with id {} does not exist", id.toString());
            throw new MedicNotFoundException("Medic with id " + id.toString() + " does not exist");
        }
        medic.setLicenseNumber(updateMedicRequestDto.getLicenseNumber());
        medic.setSpecialty(updateMedicRequestDto.getSpecialty());
        return MapperService.buildMedicDto(medicDao.update(medic));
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

        List<Medic> existingMedics = medicDao.findAll(null, null, createFullMedicRequestDto.getLicenseNumber());
        Medic existingMedic = existingMedics.isEmpty() ? null : existingMedics.get(0);
        if (existingMedic != null) {
            UpdateUserRequestDto updateUserRequestDto = new UpdateUserRequestDto(
                    createFullMedicRequestDto.getFirstName(),
                    createFullMedicRequestDto.getLastName(),
                    createFullMedicRequestDto.getDateOfBirth(),
                    createFullMedicRequestDto.getEmail(),
                    createFullMedicRequestDto.getMobile());
            List<UserDto> users = userService.findAll(null, existingMedic.getUser().getIdNumber(), null);
            if (users.isEmpty()) {
                LOGGER.error("User not found for existing medic with idNumber: {}",
                        existingMedic.getUser().getIdNumber());
                throw new UserNotFoundException(
                        "User not found for existing medic with idNumber: " + existingMedic.getUser().getIdNumber());
            }
            UUID userId = users.get(0).getId();
            userService.update(userId, updateUserRequestDto);

            existingMedic.setSpecialty(createFullMedicRequestDto.getSpecialty());
            medicDao.update(existingMedic);
            return MapperService.buildMedicDto(existingMedic);
        } else {
            final List<UserDto> existingUsers = userService.findAll(null, createFullMedicRequestDto.getIdNumber(), null);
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
                Medic newMedic = new Medic(MapperService.buildUserFromDto(newUser),
                        createFullMedicRequestDto.getLicenseNumber(),
                        createFullMedicRequestDto.getSpecialty());
                return MapperService.buildMedicDto(medicDao.create(newMedic));
            } else {
                UpdateUserRequestDto updateUserRequestDto = new UpdateUserRequestDto(
                        createFullMedicRequestDto.getFirstName(),
                        createFullMedicRequestDto.getLastName(),
                        createFullMedicRequestDto.getDateOfBirth(),
                        createFullMedicRequestDto.getEmail(),
                        createFullMedicRequestDto.getMobile());
                userService.update(existingUser.getId(), updateUserRequestDto);
                Medic newMedic = new Medic(MapperService.buildUserFromDto(existingUser),
                        createFullMedicRequestDto.getLicenseNumber(),
                        createFullMedicRequestDto.getSpecialty());
                return MapperService.buildMedicDto(medicDao.create(newMedic));
            }
        }
    }

}
