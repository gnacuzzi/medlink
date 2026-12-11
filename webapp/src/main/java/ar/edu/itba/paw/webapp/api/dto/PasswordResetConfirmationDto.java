package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.webapp.constraints.PasswordsMatch;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@PasswordsMatch(passwordConfirmField = "repeatPassword", message = "Passwords must match")
public class PasswordResetConfirmationDto {

    @NotBlank(message = "Token is required")
    @Size(max = 128, message = "Token is invalid")
    private String token;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Password confirmation is required")
    private String repeatPassword;

    public String getToken() {
        return token;
    }

    public void setToken(final String token) {
        this.token = token;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public String getRepeatPassword() {
        return repeatPassword;
    }

    public void setRepeatPassword(final String repeatPassword) {
        this.repeatPassword = repeatPassword;
    }
}
