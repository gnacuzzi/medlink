package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AppointmentServiceImplTest {

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    @Mock
    private AppointmentDao appointmentDaoMock;

    @Test
    public void testCreateAppointment(){

    }

    @Test
    public void testUpdateAppointment(){

    }

    @Test
    public void testGetMedicAppointmentsByDate(){

    }

    @Test
    public void testGetTimeSlotsAvailableByDate(){

    }

}
