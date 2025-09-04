package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicDao;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)

public class MedicServiceImplTest {

    @InjectMocks
    private MedicServiceImpl medicService;

    @Mock
    private MedicDao medicDaoMock;

}
