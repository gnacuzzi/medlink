package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class RequestNewPasswordForm {
    
    @NotBlank(message = "{passwordResetRequestForm.email.required}")
    @Email(message = "{passwordResetRequestForm.email.invalid}")
    private String email;

    public RequestNewPasswordForm() {
        // Empty constructor
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
