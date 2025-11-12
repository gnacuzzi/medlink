package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RequestPrescriptionServiceImplTest {

    @InjectMocks
    private RequestPrescriptionServiceImpl requestPrescriptionService;

    @Mock
    private PrescriptionDao prescriptionDaoMock;

    @Mock
    private FileService fileServiceMock;

    @Mock
    private PatientDao patientDaoMock;

    @Mock
    private MedicDao medicDaoMock;

    @Mock
    private EmailService emailServiceMock;


    @Test
    public void testRequestRefillSuccess() {
        // 1. Precondiciones

        // 2. Ejercitar la class under test

        // 3. Postcondiciones
    }

    @Test
    public void testRequestRefillFail() {
        // 1. Precondiciones

        // 2. Ejercitar la class under test

        // 3. Postcondiciones
    }

    @Test
    public void testApproveSuccess() {
        // 1. Precondiciones

        // 2. Ejercitar la class under test

        // 3. Postcondiciones
    }


    @Test
    public void testApproveFail() {
        // 1. Precondiciones

        // 2. Ejercitar la class under test

        // 3. Postcondiciones
    }

    @Test
    public void testRejectSuccess() {
        // 1. Precondiciones

        // 2. Ejercitar la class under test

        // 3. Postcondiciones
    }


    @Test
    public void testRejectFail() {
        // 1. Precondiciones

        // 2. Ejercitar la class under test

        // 3. Postcondiciones
    }


}
