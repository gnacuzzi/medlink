package ar.edu.itba.paw.interfaces;

public interface PasswordResetService {
    void requestReset(String email);

    String confirmReset(String token, String rawNewPassword);
}
