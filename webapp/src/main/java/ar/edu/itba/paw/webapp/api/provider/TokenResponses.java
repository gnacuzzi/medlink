package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.webapp.api.dto.TokenResponseDto;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;

public final class TokenResponses {

    private TokenResponses() {
    }

    public static Response issued(final AuthenticationTokens tokens) {
        return Response.ok(new TokenResponseDto(tokens.getTokenType(), tokens.getExpiresIn()))
                .header("X-Access-Token", tokens.getAccessToken())
                .header("X-Refresh-Token", tokens.getRefreshToken())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }
}
