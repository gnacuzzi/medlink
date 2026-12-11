package ar.edu.itba.paw.webapp.api.dto;

import javax.validation.constraints.NotBlank;

public class RefreshTokenRequestDto {

    @NotBlank
    private String refreshToken;

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(final String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
