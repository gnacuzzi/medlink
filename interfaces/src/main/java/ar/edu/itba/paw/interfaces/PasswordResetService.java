package ar.edu.itba.paw.interfaces;

public interface PasswordResetService {
    void requestReset(String email);

    void confirmReset(String token, String rawNewPassword);
}
