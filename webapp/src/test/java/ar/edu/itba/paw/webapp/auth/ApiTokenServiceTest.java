package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.User;
import org.junit.Before;
import org.junit.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ApiTokenServiceTest {

    private static final byte[] SIGNING_KEY = "test-signing-key-with-enough-entropy".getBytes(StandardCharsets.UTF_8);
    private static final UUID ROLE_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");

    private static final UUID USER_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");

    private final User user = new User();
    private ApiTokenService tokenService;
    private PawUserDetails principal;

    @Before
    public void setUp() {
        user.setId(USER_ID);
        user.setEmail("medic@example.com");
        user.setPasswordHash("original-hash");
        final UserService userService = mock(UserService.class);
        when(userService.findById(USER_ID)).thenReturn(Optional.of(user));
        tokenService = new ApiTokenService(new ByteArrayResource(SIGNING_KEY), userService);
        principal = currentPrincipal();
    }

    private PawUserDetails currentPrincipal() {
        return new PawUserDetails(
                ROLE_ID,
                user.getEmail(),
                "",
                List.of(new SimpleGrantedAuthority("ROLE_MEDIC")),
                user.getId(),
                tokenService.credentialVersion(user.getPasswordHash())
        );
    }

    @Test
    public void expiredAccessTokenIsRejected() throws Exception {
        final String token = token("access", Instant.now().minusSeconds(1).getEpochSecond(), true);

        assertNull(tokenService.parseAccessToken(token));
    }

    @Test
    public void refreshTokenCanRefreshButCannotAuthenticateApiRequests() {
        final String refreshToken = tokenService.issueRefreshToken(principal);

        final PawUserDetails refreshed = tokenService.parseRefreshToken(refreshToken);
        assertNotNull(refreshed);
        assertEquals(ROLE_ID, refreshed.getRoleId());
        assertEquals("medic@example.com", refreshed.getUsername());
        assertNull(tokenService.parseAccessToken(refreshToken));
    }

    @Test
    public void accessTokenCannotBeUsedAsARefreshToken() {
        final String accessToken = tokenService.issueAccessToken(principal);

        assertNotNull(tokenService.parseAccessToken(accessToken));
        assertNull(tokenService.parseRefreshToken(accessToken));
    }

    @Test
    public void oldAccessAndRefreshTokensAreRejectedAfterPasswordChange() {
        final String accessToken = tokenService.issueAccessToken(principal);
        final String refreshToken = tokenService.issueRefreshToken(principal);
        assertNotNull(tokenService.parseAccessToken(accessToken));
        assertNotNull(tokenService.parseRefreshToken(refreshToken));

        user.setPasswordHash("new-hash");

        assertNull(tokenService.parseAccessToken(accessToken));
        assertNull(tokenService.parseRefreshToken(refreshToken));
        final PawUserDetails newPrincipal = currentPrincipal();
        assertNotNull(tokenService.parseAccessToken(tokenService.issueAccessToken(newPrincipal)));
        assertNotNull(tokenService.parseRefreshToken(tokenService.issueRefreshToken(newPrincipal)));
    }

    @Test
    public void emailChangeKeepsExistingTokensUsableWithTheCurrentEmail() {
        final String accessToken = tokenService.issueAccessToken(principal);
        user.setEmail("updated@example.com");

        final Authentication parsed = tokenService.parseAccessToken(accessToken);
        assertNotNull(parsed);
        assertEquals(user.getEmail(), parsed.getName());
    }

    @Test
    public void tokenIssuedBeforeCredentialVersionsIsRejected() throws Exception {
        final String token = token("access", Instant.now().plusSeconds(60).getEpochSecond(), false);

        assertNull(tokenService.parseAccessToken(token));
    }

    private String token(final String use, final long expiresAt, final boolean includeCredentialVersion) throws Exception {
        final String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        final String credentialClaims = includeCredentialVersion
                ? "\"userId\":\"" + USER_ID + "\",\"credentialVersion\":\"" + principal.getCredentialVersion() + "\","
                : "";
        final String payload = "{"
                + "\"sub\":\"medic@example.com\","
                + "\"resourceId\":\"" + ROLE_ID + "\","
                + credentialClaims
                + "\"roles\":\"ROLE_MEDIC\","
                + "\"use\":\"" + use + "\","
                + "\"iat\":" + (expiresAt - 60) + ","
                + "\"exp\":" + expiresAt
                + "}";
        final String signingInput = encode(header.getBytes(StandardCharsets.UTF_8))
                + "." + encode(payload.getBytes(StandardCharsets.UTF_8));
        final Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SIGNING_KEY, "HmacSHA256"));
        return signingInput + "." + encode(mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8)));
    }

    private String encode(final byte[] value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }
}
