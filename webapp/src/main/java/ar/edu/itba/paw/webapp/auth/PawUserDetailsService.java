package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.InvalidStateException;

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

        final Patient patient = patientService.findByUserId(user.getId());
        if (patient != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_PATIENT"));
        }
        final Medic medic = medicService.findByUserId(user.getId());
        if (medic != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_MEDIC"));
        }

        // TODO: implementar lógica a futuro para que no cargue ambos roles al mismo
        // tiempo.
        if ((medic != null && patient != null) || (medic == null && patient == null)) {
            throw new InvalidStateException();
        }

        final UUID id = medic != null ? medic.getId() : patient.getId();

        return new PawUserDetails(id, user.getEmail(), user.getPasswordHash(), authorities);

    }
}
