package ar.edu.itba.paw.webapp.auth;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;
import java.util.UUID;

public class PawUserDetails extends User {

    private static final long serialVersionUID = 1L;
    private final UUID roleId;
    private final UUID userId;
    private final String credentialVersion;

    public PawUserDetails(UUID roleId, String username, String password,
            Collection<? extends GrantedAuthority> authorities) {
        this(roleId, username, password, authorities, null, null);
    }

    public PawUserDetails(UUID roleId, String username, String password,
            Collection<? extends GrantedAuthority> authorities, UUID userId, String credentialVersion) {
        super(username, password, authorities);
        this.roleId = roleId;
        this.userId = userId;
        this.credentialVersion = credentialVersion;
    }

    public UUID getRoleId() {
        return roleId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getCredentialVersion() {
        return credentialVersion;
    }

    public boolean isPatient() {
        return this.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_PATIENT"));
    }

    public boolean isMedic() {
        return this.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_MEDIC"));
    }
}
