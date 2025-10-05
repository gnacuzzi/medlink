package ar.edu.itba.paw.interfaces;

import java.util.UUID;

public interface PasswordResetService {
    void requestReset(String email);            // genera token y envía mail (respuesta neutra)
    UUID validateToken(String token);           // devuelve userId si es válido
    boolean confirmReset(String token, String rawNewPassword);
}

