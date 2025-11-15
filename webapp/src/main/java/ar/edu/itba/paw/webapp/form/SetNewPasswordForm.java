package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.constraints.PasswordsMatch;

import javax.validation.constraints.NotBlank;

@PasswordsMatch(
        message = "{validation.passwordsMatch}",
        passwordField = "password",
        passwordConfirmField = "confirmPassword")
public class SetNewPasswordForm {

    @NotBlank
    private String token;

    @NotBlank(message = "{passwordResetForm.password.required}")
    private String password;

    @NotBlank(message = "{passwordResetForm.password.required}")
    private String confirmPassword;

    public SetNewPasswordForm() {
        // Empty constructor
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

}
