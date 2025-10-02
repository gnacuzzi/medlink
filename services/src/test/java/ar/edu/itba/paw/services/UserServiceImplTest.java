package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.User;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserDao userDao;

    @Test
    public void testIsMobileInUseTrue() {
        // 1. Precondiciones
        String mobile = "123456789";
        UUID excludeUserId = null;
        
        User user1 = new User();
        user1.setId(UUID.randomUUID());
        user1.setMobile(mobile);
        
        when(userDao.findAll(null, null, mobile)).thenReturn(List.of(user1));
        
        // 2. Ejercitar la class under test
        boolean result = userService.isMobileInUse(mobile, excludeUserId);
        
        // 3. Postcondiciones
        assertTrue(result);
    }

    @Test
    public void testIsMobileInUseFalse() {
        // 1. Precondiciones
        String mobile = "123456789";
        UUID excludeUserId = null;
        
        when(userDao.findAll(null, null, mobile)).thenReturn(List.of());
        
        // 2. Ejercitar la class under test
        boolean result = userService.isMobileInUse(mobile, excludeUserId);
        
        // 3. Postcondiciones
        assertFalse(result);
    }

    @Test
    public void testIsEmailInUseTrue() {
        // 1. Precondiciones
        String email = "test@example.com";
        UUID excludeUserId = null;
        
        User user1 = new User();
        user1.setId(UUID.randomUUID());
        user1.setEmail(email);
        
        when(userDao.findAll(email, null, null)).thenReturn(List.of(user1));
        
        // 2. Ejercitar la class under test
        boolean result = userService.isEmailInUse(email, excludeUserId);
        
        // 3. Postcondiciones
        assertTrue(result);
    }

    @Test
    public void testIsEmailInUseFalse() {
        // 1. Precondiciones
        String email = "test@example.com";
        UUID excludeUserId = null;
        
        when(userDao.findAll(email, null, null)).thenReturn(List.of());
        
        // 2. Ejercitar la class under test
        boolean result = userService.isEmailInUse(email, excludeUserId);
        
        // 3. Postcondiciones
        assertFalse(result);
    }

    @Test
    public void testIsMobileInUseWithExcludeUser() {
        // 1. Precondiciones
        String mobile = "123456789";
        UUID excludeUserId = UUID.randomUUID();
        
        User user1 = new User();
        user1.setId(excludeUserId);
        user1.setMobile(mobile);
        
        when(userDao.findAll(null, null, mobile)).thenReturn(List.of(user1));
        
        // 2. Ejercitar la class under test
        boolean result = userService.isMobileInUse(mobile, excludeUserId);
        
        // 3. Postcondiciones
        assertFalse(result); // Should be false because the only user with this mobile is excluded
    }

    @Test
    public void testIsEmailInUseWithExcludeUser() {
        // 1. Precondiciones
        String email = "test@example.com";
        UUID excludeUserId = UUID.randomUUID();
        
        User user1 = new User();
        user1.setId(excludeUserId);
        user1.setEmail(email);
        
        when(userDao.findAll(email, null, null)).thenReturn(List.of(user1));
        
        // 2. Ejercitar la class under test
        boolean result = userService.isEmailInUse(email, excludeUserId);
        
        // 3. Postcondiciones
        assertFalse(result); // Should be false because the only user with this email is excluded
    }

    @Test
    public void testIsMobileInUseNullOrEmpty() {
        // 1. Precondiciones - mobile null
        
        // 2. Ejercitar la class under test
        boolean resultNull = userService.isMobileInUse(null, null);
        boolean resultEmpty = userService.isMobileInUse("", null);
        boolean resultWhitespace = userService.isMobileInUse("   ", null);
        
        // 3. Postcondiciones
        assertFalse(resultNull);
        assertFalse(resultEmpty);
        assertFalse(resultWhitespace);
    }

    @Test
    public void testIsEmailInUseNullOrEmpty() {
        // 1. Precondiciones - email null
        
        // 2. Ejercitar la class under test
        boolean resultNull = userService.isEmailInUse(null, null);
        boolean resultEmpty = userService.isEmailInUse("", null);
        boolean resultWhitespace = userService.isEmailInUse("   ", null);
        
        // 3. Postcondiciones
        assertFalse(resultNull);
        assertFalse(resultEmpty);
        assertFalse(resultWhitespace);
    }
}
