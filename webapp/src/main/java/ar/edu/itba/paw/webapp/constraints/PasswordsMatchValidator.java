package ar.edu.itba.paw.webapp.constraints;

import ar.edu.itba.paw.webapp.form.MedicForm;
import ar.edu.itba.paw.webapp.form.PatientForm;
import ar.edu.itba.paw.webapp.form.SetNewPasswordForm;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class PasswordsMatchValidator implements ConstraintValidator<PasswordsMatch, Object> {

    @Override
    public void initialize(PasswordsMatch constraintAnnotation) {
    }

    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context) {
        if (obj == null) {
            return true;
        }
        
        String password = null;
        String confirmPassword = null;
        
        if (obj instanceof MedicForm) {
            MedicForm form = (MedicForm) obj;
            password = form.getPassword();
            confirmPassword = form.getConfirmPassword();
        } else if (obj instanceof PatientForm) {
            PatientForm form = (PatientForm) obj;
            password = form.getPassword();
            confirmPassword = form.getConfirmPassword();
        } else if (obj instanceof SetNewPasswordForm) {
            SetNewPasswordForm form = (SetNewPasswordForm) obj;
            password = form.getPassword();
            confirmPassword = form.getConfirmPassword();
        }
        //todo: dos caminos, usar reflection para obtener los campos (mandarle la clase correcta)

        if (password == null || confirmPassword == null) {
            return true;
        }
        
        return password.equals(confirmPassword);
    }
}
