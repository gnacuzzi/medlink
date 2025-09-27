package ar.edu.itba.paw.webapp.form;


import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class SetNewPasswordForm {

    @NotBlank(message = "Token is required")
    //todo: custom message
    private String token;

    @NotBlank(message = "{passwordResetForm.password.required}")
    private String password;

    public SetNewPasswordForm() {
        // Empty constructor
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

}
