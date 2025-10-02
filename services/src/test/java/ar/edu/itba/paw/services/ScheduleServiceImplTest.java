package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ScheduleDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ScheduleServiceImplTest {

    @InjectMocks
    private ScheduleServiceImpl scheduleService;

    @Mock
    private ScheduleDao scheduleDaoMock;

    @Test
    public void testCreateSchedule(){

    }

    @Test
    public void testUpdateSchedule(){

    }

    @Test
    public void testUpdateAllMedicSchedules(){

    }

    @Test
    public void testValidateSchedules(){

    }

}
