package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {

    @InjectMocks
    private UserServiceImpl us;

    @Mock
    private UserDao userDaoMock;


    /*
    @Test
    public void testFindByIdSuccess(){
        // 1. Precondiciones
        when(userDaoMock.findById(eq(VALID_ID)))
                .thenReturn(Optional.of(new User(VALID_ID, TEST_USERNAME)));

        // 2. Ejercitar la class under class
        Optional<User> maybeUser = us.findById(VALID_ID);

        // 3. Postcondiciones
        assertNotNull(maybeUser);
        assertTrue(maybeUser.isPresent());
        assertEquals(VALID_ID, maybeUser.get().getId());
    }
     */


}
