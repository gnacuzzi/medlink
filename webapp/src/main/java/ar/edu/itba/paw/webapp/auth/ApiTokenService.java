package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.User;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Emite y valida JWT (HS256) propios: un access token de corta duración para llamar a la API
 * y un refresh token de larga duración que solo sirve para renovar el par en POST /token.
 */
@Component
public class ApiTokenService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String JWT_HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final long ACCESS_EXPIRATION_SECONDS = 900;
    private static final long REFRESH_EXPIRATION_SECONDS = 7 * 24 * 3600;

    static final String USE_ACCESS = "access";
    static final String USE_REFRESH = "refresh";

    private final byte[] signingKey;
    private final UserService userService;

    public ApiTokenService(@Value("classpath:jwt.key") final org.springframework.core.io.Resource signingKeyResource,
                           final UserService userService) {
        this.userService = userService;
        try {
            this.signingKey = signingKeyResource.getInputStream().readAllBytes();
        } catch (Exception e) {
            throw new IllegalStateException("Could not load API token signing key", e);
        }
    }

    String credentialVersion(final String passwordHash) {
        return sign("credential-version:" + passwordHash);
    }

    public String issueAccessToken(final PawUserDetails userDetails) {
        return issue(userDetails, USE_ACCESS, ACCESS_EXPIRATION_SECONDS);
    }

    public String issueRefreshToken(final PawUserDetails userDetails) {
        return issue(userDetails, USE_REFRESH, REFRESH_EXPIRATION_SECONDS);
    }

    private String issue(final PawUserDetails userDetails, final String use, final long ttlSeconds) {
        final long issuedAt = Instant.now().getEpochSecond();
        final String roles = userDetails.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .reduce((left, right) -> left + "," + right)
                .orElse("");

        final String payload = "{"
                + "\"sub\":\"" + escapeJson(userDetails.getUsername()) + "\","
                + "\"userId\":\"" + userDetails.getUserId() + "\","
                + "\"resourceId\":\"" + userDetails.getRoleId() + "\","
                + "\"credentialVersion\":\"" + userDetails.getCredentialVersion() + "\","
                + "\"roles\":\"" + escapeJson(roles) + "\","
                + "\"use\":\"" + use + "\","
                + "\"iat\":" + issuedAt + ","
                + "\"exp\":" + (issuedAt + ttlSeconds)
                + "}";

        final String signingInput = encode(JWT_HEADER.getBytes(StandardCharsets.UTF_8))
                + "." + encode(payload.getBytes(StandardCharsets.UTF_8));
        return signingInput + "." + sign(signingInput);
    }

    /** Autenticación a partir de un access token (los refresh tokens no sirven para llamar a la API). */
    public Authentication parseAccessToken(final String token) {
        final PawUserDetails principal = parse(token, USE_ACCESS);
        if (principal == null) {
            return null;
        }
        return new UsernamePasswordAuthenticationToken(principal, token, principal.getAuthorities());
    }

    /** Principal a partir de un refresh token válido, para reemitir el par de tokens. */
    public PawUserDetails parseRefreshToken(final String token) {
        return parse(token, USE_REFRESH);
    }

    private PawUserDetails parse(final String token, final String expectedUse) {
        if (token == null || token.isBlank()) {
            return null;
        }

        final String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return null;
        }

        final String signingInput = parts[0] + "." + parts[1];
        if (!constantTimeEquals(parts[2], sign(signingInput))) {
            return null;
        }

        final String payload;
        try {
            payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return null;
        }

        final String subject = stringClaim(payload, "sub");
        final String userIdClaim = stringClaim(payload, "userId");
        final String resourceId = stringClaim(payload, "resourceId");
        final String version = stringClaim(payload, "credentialVersion");
        final String roles = stringClaim(payload, "roles");
        final String use = stringClaim(payload, "use");
        final Long expiresAt = numberClaim(payload, "exp");

        if (subject == null || userIdClaim == null || resourceId == null || version == null || use == null || expiresAt == null
                || !expectedUse.equals(use)
                || Instant.now().getEpochSecond() >= expiresAt) {
            return null;
        }

        final UUID roleId;
        final UUID userId;
        try {
            roleId = UUID.fromString(resourceId);
            userId = UUID.fromString(userIdClaim);
        } catch (IllegalArgumentException e) {
            return null;
        }

        final User user = userService.findById(userId).orElse(null);
        if (user == null || !constantTimeEquals(version, credentialVersion(user.getPasswordHash()))) {
            return null;
        }

        final Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (roles != null && !roles.isBlank()) {
            List.of(roles.split(",")).stream()
                    .filter(role -> !role.isBlank())
                    .map(SimpleGrantedAuthority::new)
                    .forEach(authorities::add);
        }

        return new PawUserDetails(roleId, user.getEmail(), "", authorities, userId, version);
    }

    public long getExpirationSeconds() {
        return ACCESS_EXPIRATION_SECONDS;
    }

    private String stringClaim(final String payload, final String name) {
        final Matcher matcher = Pattern.compile("\"" + Pattern.quote(name) + "\":\"((?:[^\"\\\\]|\\\\.)*)\"")
                .matcher(payload);
        if (!matcher.find()) {
            return null;
        }
        return matcher.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private Long numberClaim(final String payload, final String name) {
        final Matcher matcher = Pattern.compile("\"" + Pattern.quote(name) + "\":(\\d+)").matcher(payload);
        if (!matcher.find()) {
            return null;
        }
        try {
            return Long.parseLong(matcher.group(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String escapeJson(final String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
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
