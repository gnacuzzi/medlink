package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ExamDao;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ExamServiceImplTest {

    @InjectMocks
    private ExamServiceImpl us;
    @Mock
    private ExamDao examDaoMock;


}
