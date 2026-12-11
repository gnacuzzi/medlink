package ar.edu.itba.paw.interfaces;

public interface AuthenticationService {
    AuthenticationTokens authenticate(String email, String password);
    AuthenticationTokens refresh(String refreshToken);
}
