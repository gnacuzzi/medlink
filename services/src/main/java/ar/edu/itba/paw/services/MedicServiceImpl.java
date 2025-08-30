package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.MedicRow;
import ar.edu.itba.paw.model.dto.UserDto;
import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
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
    public Medic findById(final UUID id) {
        MedicRow row = medicDao.findById(id);
        if (row == null) return null;
        return buildMedicFromRow(row);
    }

    @Override
    public Medic findByUserId(final UUID userId) {
        MedicRow row = medicDao.findByUserId(userId);
        if (row == null) return null;
        return buildMedicFromRow(row);
    }

    @Override
    public Medic findByLicenseNumber(final String licenseNumber) {
        MedicRow row = medicDao.findByLicenseNumber(licenseNumber);
        if (row == null) return null;
        return buildMedicFromRow(row);
    }

    @Override
    public List<Medic> findBySpecialty(final String specialty) {
        List<MedicRow> rows = medicDao.findBySpecialty(specialty);
        return rows.stream()
                .map(this::buildMedicFromRow)
                .toList();
    }

    @Override
    public List<Medic> findAll() {
        List<MedicRow> rows = medicDao.findAll();
        return rows.stream()
                .map(this::buildMedicFromRow)
                .toList();
    }

    @Override
    public Medic create(final UUID userId, final String licenseNumber, final String specialty) {
        MedicRow row = medicDao.create(userId, licenseNumber, specialty);
        return buildMedicFromRow(row);
    }

    @Override
    public Medic update(final Medic medic) {
        // Convert Medic to MedicRow for update
        MedicRow row = new MedicRow();
        row.setId(medic.getId());
        row.setUserId(medic.getUser().getId());
        row.setLicenseNumber(medic.getLicenseNumber());
        row.setSpecialty(medic.getSpecialty());
        row.setCreatedAt(medic.getCreatedAt());
        row.setUpdatedAt(medic.getUpdatedAt());
        
        MedicRow updatedRow = medicDao.update(row);
        return buildMedicFromRow(updatedRow);
    }

    @Override
    public void delete(final UUID id) {
        medicDao.delete(id);
    }

    @Override
    public List<Medic> findMedicsWithFilters(final String specialty, final String licenseNumber) {
        List<Medic> medics = findAll();
        
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            final Medic medic = findByLicenseNumber(licenseNumber);
            if (medic == null) {
                return List.of();
            }
            medics = List.of(medic);
        }
        
        if (specialty != null && !specialty.trim().isEmpty()) {
            medics = medics.stream()
                    .filter(medic -> medic.getSpecialty().toLowerCase().contains(specialty.toLowerCase()))
                    .toList();
        }
        
        return medics;
    }

    @Override
    public Medic createOrUpdateMedic(final String email, final String licenseNumber, final String specialty,
                                     final String idNumber, final String firstName, final String lastName,
                                     final String mobile) {
        
        Medic existingMedic = findByLicenseNumber(licenseNumber);
        
        if (existingMedic != null) {
            existingMedic.setSpecialty(specialty);
            return update(existingMedic);
        }
        
        UserDto userDto = null;
        
        // Try to find user by email using findAll method
        if (email != null && !email.trim().isEmpty()) {
            List<UserDto> users = userService.findAll(email, null);
            if (!users.isEmpty()) {
                userDto = users.get(0);
            }
        }
        
        if (userDto == null) {
            if (email == null || idNumber == null || firstName == null || lastName == null || 
                mobile == null) {
                throw new IllegalArgumentException("User data required: email, idNumber, firstName, lastName, mobile, passwordHash");
            }
            final String defaultPasswordHash = "hardcoded_default_password_hash_123";
            final CreateUserRequestDto userRequest = new CreateUserRequestDto(
                idNumber, firstName, lastName, null, email, mobile, defaultPasswordHash
            );
            userDto = userService.create(userRequest);
        }
        
        return create(userDto.getId(), licenseNumber, specialty);
    }

    private Medic buildMedicFromRow(MedicRow row) {
        UserDto userDto = userService.findById(row.getUserId());
        if (userDto == null) {
            throw new IllegalStateException("User not found for medic: " + row.getId());
        }
        
        // Convert UserDto to User for compatibility
        User user = convertUserDtoToUser(userDto);
        
        Medic medic = new Medic(user, row.getLicenseNumber(), row.getSpecialty());
        medic.setId(row.getId());
        medic.setCreatedAt(row.getCreatedAt());
        medic.setUpdatedAt(row.getUpdatedAt());
        return medic;
    }

    // Temporary method to convert UserDto to User - should be refactored later
    private User convertUserDtoToUser(UserDto userDto) {
        if (userDto == null) return null;
        User user = new User(userDto.getIdNumber(), userDto.getFirstName(), userDto.getLastName(),
                           userDto.getDateOfBirth(), userDto.getEmail(), userDto.getMobile(), null);
        user.setId(userDto.getId());
        return user;
    }
}
