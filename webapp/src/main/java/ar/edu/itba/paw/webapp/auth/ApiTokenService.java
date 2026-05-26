package ar.edu.itba.paw.webapp.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Component
public class ApiTokenService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final long EXPIRATION_SECONDS = 3600;

    private final byte[] signingKey;

    public ApiTokenService(@Value("classpath:rememberme.key") final org.springframework.core.io.Resource signingKeyResource) {
        try {
            this.signingKey = signingKeyResource.getInputStream().readAllBytes();
        } catch (Exception e) {
            throw new IllegalStateException("Could not load API token signing key", e);
        }
    }

    public String issue(final PawUserDetails userDetails) {
        final long expiresAt = Instant.now().plusSeconds(EXPIRATION_SECONDS).getEpochSecond();
        final String roles = userDetails.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .reduce((left, right) -> left + "," + right)
                .orElse("");

        final String payload = String.join("|",
                userDetails.getUsername(),
                userDetails.getRoleId().toString(),
                roles,
                Long.toString(expiresAt));

        final String encodedPayload = encode(payload.getBytes(StandardCharsets.UTF_8));
        final String signature = sign(encodedPayload);

        return encodedPayload + "." + signature;
    }

    public Authentication parse(final String token) {
        if (token == null || token.isBlank()) {
            return null;
        }

        final String[] parts = token.split("\\.");
        if (parts.length != 2) {
            return null;
        }

        final String encodedPayload = parts[0];
        final String signature = parts[1];
        final String expectedSignature = sign(encodedPayload);

        if (!constantTimeEquals(signature, expectedSignature)) {
            return null;
        }

        final String payload = new String(Base64.getUrlDecoder().decode(encodedPayload), StandardCharsets.UTF_8);
        final String[] fields = payload.split("\\|", -1);
        if (fields.length != 4) {
            return null;
        }

        final String username = fields[0];
        final UUID roleId;
        final long expiresAt;

        try {
            roleId = UUID.fromString(fields[1]);
            expiresAt = Long.parseLong(fields[3]);
        } catch (IllegalArgumentException e) {
            return null;
        }

        if (Instant.now().getEpochSecond() >= expiresAt) {
            return null;
        }

        final Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (!fields[2].isBlank()) {
            final List<String> roles = List.of(fields[2].split(","));
            roles.stream()
                    .filter(role -> !role.isBlank())
                    .map(SimpleGrantedAuthority::new)
                    .forEach(authorities::add);
        }

        final PawUserDetails principal = new PawUserDetails(roleId, username, "", authorities);
        return new UsernamePasswordAuthenticationToken(principal, token, authorities);
    }

    public long getExpirationSeconds() {
        return EXPIRATION_SECONDS;
    }

    private String sign(final String value) {
        try {
            final Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(signingKey, HMAC_ALGORITHM));
            return encode(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Could not sign API token", e);
        }
    }

    private String encode(final byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean constantTimeEquals(final String left, final String right) {
        if (left == null || right == null || left.length() != right.length()) {
            return false;
        }

        int result = 0;
        for (int i = 0; i < left.length(); i++) {
            result |= left.charAt(i) ^ right.charAt(i);
        }
        return result == 0;
    }
}
