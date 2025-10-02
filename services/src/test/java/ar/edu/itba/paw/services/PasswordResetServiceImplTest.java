package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PasswordResetTokenDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PasswordResetServiceImplTest {

    @InjectMocks
    private PasswordResetServiceImpl passwordResetService;

    @Mock
    private PasswordResetTokenDao passwordResetTokenDaoMock;

    @Test
    public void testRequestReset(){

    }

    @Test
    public void testValidateToken(){

    }

    @Test
    public void testConfirmReset(){

    }
}
