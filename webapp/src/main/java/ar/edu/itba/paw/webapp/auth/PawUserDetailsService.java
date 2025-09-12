package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;

@Component
public class PawUserDetailsService implements UserDetailsService {

    private UserService userService;

    public PawUserDetailsService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        final User user = userService.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User with email " + username + " not found");
        }

        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();

        if (user.isPatient(user.getId())) {
            authorities.add(new SimpleGrantedAuthority("ROLE_PATIENT"));
        }
        if (user.isMedic(user.getId())) {
            authorities.add(new SimpleGrantedAuthority("ROLE_MEDIC"));
        }

        return new PawUserDetails(user.getEmail(), user.getPassword(), authorities);

    }
}
