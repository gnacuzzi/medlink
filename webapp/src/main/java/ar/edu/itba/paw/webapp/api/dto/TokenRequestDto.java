package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.webapp.constraints.ValidTokenRequest;

import javax.validation.constraints.Email;

@ValidTokenRequest
public class TokenRequestDto {

    @Email(message = "{patientForm.email.invalid}")
    private String email;

    private String password;

    private String refreshToken;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(final String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
