package ar.edu.itba.paw.webapp.auth;

import org.junit.Before;
import org.junit.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class ApiTokenServiceTest {

    private static final byte[] SIGNING_KEY = "test-signing-key-with-enough-entropy".getBytes(StandardCharsets.UTF_8);
    private static final UUID ROLE_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");

    private ApiTokenService tokenService;
    private PawUserDetails principal;

    @Before
    public void setUp() {
        tokenService = new ApiTokenService(new ByteArrayResource(SIGNING_KEY));
        principal = new PawUserDetails(
                ROLE_ID,
                "medic@example.com",
                "",
                List.of(new SimpleGrantedAuthority("ROLE_MEDIC"))
        );
    }

    @Test
    public void expiredAccessTokenIsRejected() throws Exception {
        final String token = token("access", Instant.now().minusSeconds(1).getEpochSecond());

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

    private String token(final String use, final long expiresAt) throws Exception {
        final String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        final String payload = "{"
                + "\"sub\":\"medic@example.com\","
                + "\"resourceId\":\"" + ROLE_ID + "\","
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
