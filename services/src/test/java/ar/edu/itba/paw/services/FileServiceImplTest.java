package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.FileDao;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)

public class FileServiceImplTest {

    @InjectMocks
    private FileServiceImpl us;
    @Mock
    private FileDao fileDaoMock;

}
