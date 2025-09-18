package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

@Component
public class PawUserDetailsService implements UserDetailsService {

    private UserService userService;
    private PatientService patientService;
    private MedicService medicService;

    public PawUserDetailsService(UserService userService, PatientService patientService, MedicService medicService) {
        this.userService = userService;
        this.patientService = patientService;
        this.medicService = medicService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        final User user = userService.findAll(username, null, null).stream().findFirst().orElse(null);
        if (user == null) {
            throw new UsernameNotFoundException("User with email " + username + " not found");
        }

        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        UUID roleId = null;

        if (userService.isPatient(user.getId())) {
            authorities.add(new SimpleGrantedAuthority("ROLE_PATIENT"));
            // Get the patient ID (role ID) by finding patient with this user ID
            Patient patient = patientService.findAll(null, null, null, null).stream()
                    .filter(p -> p.getUser() != null && p.getUser().getId().equals(user.getId()))
                    .findFirst().orElse(null);
            if (patient != null) {
                roleId = patient.getId();
            } else {
                roleId = user.getId(); // fallback
            }
        }
        if (userService.isMedic(user.getId())) {
            authorities.add(new SimpleGrantedAuthority("ROLE_MEDIC"));
            // Get the medic ID (role ID) by finding medic with this user ID
            Medic medic = medicService.findAll(user.getId(), null, null).stream()
                    .findFirst().orElse(null);
            if (medic != null) {
                roleId = medic.getId();
            } else {
                roleId = user.getId(); // fallback
            }
        }

        // If no role found, use user ID as fallback
        if (roleId == null) {
            roleId = user.getId();
        }

        return new PawUserDetails(roleId, user.getEmail(), user.getPasswordHash(), authorities);

    }
}
