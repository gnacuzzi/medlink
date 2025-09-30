package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.model.User;


import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {


    private static final UUID   NON_EXISTENT_USER_ID  = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    private static final UUID   INVALID_USER_ID  = null;
    private static final String  ID_NUMBER = "DNI1234567";
    private static final String  FIRST     = "Ada";
    private static final String  LAST      = "Lovelace";
    private static final LocalDate DOB     = LocalDate.of(1990, 1, 1);
    private static final String  EMAIL     = "ada@example.com";
    private static final String  MOBILE    = "+54-11-5555-0000";
    private static final String  PWD_HASH  = "$2a$10$hashDeEjemplo";
    
    @InjectMocks
    private UserServiceImpl us;

    @Mock
    private UserDao userDaoMock;

    @Test
    public void testFindByEmailSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        when(userDaoMock.findAll(EMAIL, null, null))
                .thenReturn(List.of(user));

        // 2. Ejercitar la class under class
        User maybeUser = us.findAll(EMAIL, null, null).get(0);

        // 3. Postcondiciones
        assertNotNull(maybeUser);
        assertEquals(EMAIL, maybeUser.getEmail());
    }

    @Test
    public void testFindByEmailIllegalArg(){
        // 1. Precondiciones
        when(userDaoMock.findAll("notAnEmail", null, null))
                .thenReturn(List.of());

        // 2. Ejercitar la class under class
        //TODO: este test es redundante porque lo unico que hace es llamar al dao
        //y se supone que el dao ya tiene sus propios tests
        List<User> users = us.findAll("notAnEmail", null, null);

        // 3. Postcondiciones
        assertTrue(users.isEmpty());
    }

    @Test
    public void testFindByMobileSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        when(userDaoMock.findAll(null, null, MOBILE))
                .thenReturn(List.of(user));

        // 2. Ejercitar la class under class
        User maybeUser = us.findAll(null, null, MOBILE).get(0);

        // 3. Postcondiciones
        assertNotNull(maybeUser);
        assertEquals(MOBILE, maybeUser.getMobile());
    }

    @Test
    public void testFindByMobileIllegalArg(){
        // 1. Precondiciones
        when(userDaoMock.findAll(null, null, "notAMobile"))
                .thenReturn(List.of());

        // 2. Ejercitar la class under class
        List<User> users = us.findAll(null, null, "notAMobile");

        // 3. Postcondiciones
        assertTrue(users.isEmpty());
    }

    @Test
    public void testFindByIdNumberSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        when(userDaoMock.findAll(null, ID_NUMBER, null))
                .thenReturn(List.of(user));

        // 2. Ejercitar la class under class
        User maybeUser = us.findAll(null, ID_NUMBER, null).get(0);

        // 3. Postcondiciones
        assertNotNull(maybeUser);
        assertEquals(ID_NUMBER, maybeUser.getIdNumber());
    }

    @Test
    public void testFindByIdNumberIllegalArg(){
        // 1. Precondiciones
        when(userDaoMock.findAll(null, "notAnIdNumber", null))
                .thenReturn(List.of());

        // 2. Ejercitar la class under class
        List<User> users = us.findAll(null, "notAnIdNumber", null);

        // 3. Postcondiciones
        assertTrue(users.isEmpty());
    }

    @Test
    public void testFindByIdNotFound(){
        // 1. Precondiciones
        when(userDaoMock.findById(eq(NON_EXISTENT_USER_ID)))
                .thenReturn(null);

        // 2. Ejercitar la class under class
        User maybeUser = us.findById(NON_EXISTENT_USER_ID);

        // 3. Postcondiciones
        assertNull(maybeUser);
    }

    @Test
    public void testFindByIdIllegalArg(){
        // 1. Precondiciones
        when(userDaoMock.findById(eq(INVALID_USER_ID)))
                .thenReturn(null);

        // 2. Ejercitar la class under class
        User maybeUser = us.findById(INVALID_USER_ID);

        // 3. Postcondiciones
        assertNull(maybeUser);
    }

    @Test
    public void testCreateSuccess(){
        // 1. Precondiciones
        User createdUser = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        when(userDaoMock.create(org.mockito.ArgumentMatchers.any(User.class)))
                .thenReturn(createdUser);
/*
        // 2. Ejercitar la class under class
        User user = us.create(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE);

        // 3. Postcondiciones
        assertNotNull(user);
        assertEquals(FIRST, user.getFirstName());
        assertEquals(LAST, user.getLastName());
        assertEquals(EMAIL, user.getEmail());
        assertEquals(MOBILE, user.getMobile());
        assertEquals(DOB, user.getDateOfBirth());
        assertEquals(ID_NUMBER, user.getIdNumber());

 */
    }

    @Test
    public void testDelete(){
        // 1. Precondiciones
        User createdUser = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        when(userDaoMock.create(org.mockito.ArgumentMatchers.any(User.class)))
                .thenReturn(createdUser);
        /*
        User user = us.create(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE);

        // 2. Ejercitar la class under class
        us.delete(user.getId());
        when(userDaoMock.findById(eq(user.getId())))
                .thenReturn(null);

        // 3. Postcondiciones
        assertNull(us.findById(user.getId()));

         */

    }

    @Test
    public void testUpdateSuccess(){
        // 1. Precondiciones
        UUID userId = UUID.randomUUID();
        String newFirstName = "Carlos";
        String newLastName = "Rodriguez";
        LocalDate newDateOfBirth = LocalDate.of(1985, 5, 15);
        String newEmail = "carlos@example.com";
        String newMobile = "+54-11-9999-0000";
        
        User existingUser = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        existingUser.setId(userId);
        
        User updatedUser = new User("DNI9876543", newFirstName, newLastName, 
                                  newDateOfBirth, newEmail, newMobile, PWD_HASH);
        updatedUser.setId(userId);

        when(userDaoMock.findById(userId)).thenReturn(existingUser);
        when(userDaoMock.update(org.mockito.ArgumentMatchers.any(User.class)))
                .thenReturn(updatedUser);

        // 2. Ejercitar la class under class
        User result = us.update(userId, newFirstName, newLastName, newDateOfBirth, newEmail, newMobile);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newFirstName, result.getFirstName());
        assertEquals(newLastName, result.getLastName());
        assertEquals(newEmail, result.getEmail());
        assertEquals(newMobile, result.getMobile());
    }


}
