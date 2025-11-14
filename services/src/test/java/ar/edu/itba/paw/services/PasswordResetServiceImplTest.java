package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.PasswordResetTokenDao;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.PasswordResetToken;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.InvalidTokenException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PasswordResetServiceImplTest {

    // Test constants
    private static final String EMAIL = "test@example.com";
    private static final String NON_EXISTENT_EMAIL = "nonexistent@example.com";
    private static final String VALID_TOKEN = "valid-token-123";
    private static final String INVALID_TOKEN = "invalid-token-456";
    private static final String EXPIRED_TOKEN = "expired-token-789";
    private static final String NEW_PASSWORD = "newPassword123";
    private static final String HASHED_PASSWORD = "$2a$10$hashedPassword";
    private static final UUID USER_ID = UUID.randomUUID();
    private static final String BASE_URL = "http://localhost:8080";

    @InjectMocks
    private PasswordResetServiceImpl passwordResetService;

    @Mock
    private PasswordResetTokenDao passwordResetTokenDaoMock;
    
    @Mock
    private UserDao userDaoMock;
    
    @Mock
    private EmailService emailServiceMock;
    
    @Mock
    private PasswordEncoder passwordEncoderMock;

    @Test
    public void testValidateTokenSuccess(){
        // 1. Precondiciones
        PasswordResetToken validResetToken = new PasswordResetToken();
        validResetToken.setToken(VALID_TOKEN);
        validResetToken.setUserId(USER_ID);
        validResetToken.setExpiresAt(LocalDateTime.now().plusHours(1));
        validResetToken.setUsedAt(null);
        
        when(passwordResetTokenDaoMock.findValidByToken(org.mockito.ArgumentMatchers.eq(VALID_TOKEN), 
                org.mockito.ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(Optional.of(validResetToken));
        
        // 2. Ejercitar la class under test
        UUID result = passwordResetService.validateToken(VALID_TOKEN);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(USER_ID, result);
    }
    
    @Test
    public void testValidateTokenInvalid(){
        // 1. Precondiciones
        when(passwordResetTokenDaoMock.findValidByToken(org.mockito.ArgumentMatchers.eq(INVALID_TOKEN), 
                org.mockito.ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test
        UUID result = passwordResetService.validateToken(INVALID_TOKEN);
        
        // 3. Postcondiciones
        assertNull(result);
    }
    
    @Test
    public void testValidateTokenEmpty(){
        // 1. Precondiciones - token vacío
        
        // 2. Ejercitar la class under test
        UUID result = passwordResetService.validateToken("");
        
        // 3. Postcondiciones
        assertNull(result);
    }
    
    @Test
    public void testValidateTokenNull(){
        // 1. Precondiciones - token null
        
        // 2. Ejercitar la class under test
        UUID result = passwordResetService.validateToken(null);
        
        // 3. Postcondiciones
        assertNull(result);
    }
    
    @Test
    public void testValidateTokenExpired(){
        // 1. Precondiciones
        when(passwordResetTokenDaoMock.findValidByToken(org.mockito.ArgumentMatchers.eq(EXPIRED_TOKEN), 
                org.mockito.ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(Optional.empty()); // Token expirado no se encuentra
        
        // 2. Ejercitar la class under test
        UUID result = passwordResetService.validateToken(EXPIRED_TOKEN);
        
        // 3. Postcondiciones
        assertNull(result);
    }

    @Test
    public void testConfirmResetSuccess(){
        // 1. Precondiciones
        PasswordResetToken validResetToken = new PasswordResetToken();
        validResetToken.setToken(VALID_TOKEN);
        validResetToken.setUserId(USER_ID);
        validResetToken.setExpiresAt(LocalDateTime.now().plusHours(1));
        validResetToken.setUsedAt(null);
        
        when(passwordResetTokenDaoMock.findValidByToken(org.mockito.ArgumentMatchers.eq(VALID_TOKEN), 
                org.mockito.ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(Optional.of(validResetToken));
        
        when(passwordEncoderMock.encode(NEW_PASSWORD))
                .thenReturn(HASHED_PASSWORD);
        
        // 2. Ejercitar la class under test
        boolean result = passwordResetService.confirmReset(VALID_TOKEN, NEW_PASSWORD);
        
        // 3. Postcondiciones
        assertTrue(result);
    }
    
    @Test
    public void testConfirmResetInvalidToken(){
        // 1. Precondiciones
        when(passwordResetTokenDaoMock.findValidByToken(org.mockito.ArgumentMatchers.eq(INVALID_TOKEN), 
                org.mockito.ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test
        boolean result = passwordResetService.confirmReset(INVALID_TOKEN, NEW_PASSWORD);
        
        // 3. Postcondiciones
        assertFalse(result);
    }
    
    @Test
    public void testConfirmResetEmptyToken(){
        // 1. Precondiciones
        
        // 2. Ejercitar la class under test
        boolean result = passwordResetService.confirmReset("", NEW_PASSWORD);
        
        // 3. Postcondiciones
        assertFalse(result);
    }
    
    @Test
    public void testConfirmResetNullToken(){
        // 1. Precondiciones
        
        // 2. Ejercitar la class under test
        boolean result = passwordResetService.confirmReset(null, NEW_PASSWORD);
        
        // 3. Postcondiciones
        assertFalse(result);
    }
    
    @Test
    public void testConfirmResetEmptyPassword(){
        // 1. Precondiciones
        
        // 2. Ejercitar la class under test
        boolean result = passwordResetService.confirmReset(VALID_TOKEN, "");
        
        // 3. Postcondiciones
        assertFalse(result);
    }
    
    @Test
    public void testConfirmResetNullPassword(){
        // 1. Precondiciones
        
        // 2. Ejercitar la class under test
        boolean result = passwordResetService.confirmReset(VALID_TOKEN, null);
        
        // 3. Postcondiciones
        assertFalse(result);
    }
    
    @Test
    public void testConfirmResetExpiredToken(){
        // 1. Precondiciones
        when(passwordResetTokenDaoMock.findValidByToken(org.mockito.ArgumentMatchers.eq(EXPIRED_TOKEN), 
                org.mockito.ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test
        boolean result = passwordResetService.confirmReset(EXPIRED_TOKEN, NEW_PASSWORD);
        
        // 3. Postcondiciones
        assertFalse(result);
    }
}
