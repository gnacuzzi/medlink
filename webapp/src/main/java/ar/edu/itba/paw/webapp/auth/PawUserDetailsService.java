package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.exceptions.InvalidStateException;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

@Component
public class PawUserDetailsService implements UserDetailsService {

    private UserService userService;
    private PatientService patientService;
    private MedicService medicService;
    private final ApiTokenService apiTokenService;

    public PawUserDetailsService(UserService userService, PatientService patientService, MedicService medicService,
                                 ApiTokenService apiTokenService) {
        this.userService = userService;
        this.patientService = patientService;
        this.medicService = medicService;
        this.apiTokenService = apiTokenService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        final User user = userService.findByEmail(username).orElse(null);
        if (user == null) {
            throw new UsernameNotFoundException("User with email " + username + " not found");
        }

        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();

        final Optional<Patient> patientOpt = patientService.findByUserId(user.getId());
        final Optional<Medic> medicOpt = medicService.findByUserId(user.getId());

        if (patientOpt.isPresent()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_PATIENT"));
        }
        
        if (medicOpt.isPresent()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_MEDIC"));
        }

        if ((medicOpt.isPresent() && patientOpt.isPresent()) || (!medicOpt.isPresent() && !patientOpt.isPresent())) {
            throw new InvalidStateException();
        }

        final UUID id = medicOpt.map(Medic::getId).orElseGet(() -> patientOpt.get().getId());

        return new PawUserDetails(id, user.getEmail(), user.getPasswordHash(), authorities, user.getId(),
                apiTokenService.credentialVersion(user.getPasswordHash()));

    }
}
