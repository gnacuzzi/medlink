package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.RequestPrescriptionNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RequestPrescriptionServiceImpl implements RequestPrescriptionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestPrescriptionServiceImpl.class);

    private final RequestPrescriptionDao requestPrescriptionDao;

    private final PatientService patientService;

    private final PrescriptionService prescriptionService;

    @Autowired
    public RequestPrescriptionServiceImpl(RequestPrescriptionDao requestPrescriptionDao,
                                          PatientService patientService,
                                          PrescriptionService prescriptionService) {
        this.requestPrescriptionDao = requestPrescriptionDao;
        this.patientService = patientService;
        this.prescriptionService = prescriptionService;
    }

    @Transactional
    @Override
    public RequestPrescription requestRefill(UUID oldPrescriptionId, UUID patientId, String patientReason) {
        Optional<Prescription> oldPrescriptionOpt = prescriptionService.findById(oldPrescriptionId);
        if (!oldPrescriptionOpt.isPresent()) {
            LOGGER.warn("Old prescription with id {} not found", oldPrescriptionId);
            throw new InvalidParameterException("Prescription not found");
        }
        Prescription oldPrescription = oldPrescriptionOpt.get();

        if (requestPrescriptionDao.existsPendingForPrescription(oldPrescriptionId, patientId)) {
            LOGGER.warn("There is already a pending request for prescription id {} by patient id {}", oldPrescriptionId, patientId);
            throw new ConflictException("There is already a pending request for this prescription");
        }

        Optional<Patient> patientOpt = patientService.findById(patientId);
        if (!patientOpt.isPresent()) {
            throw new InvalidParameterException("Patient not found");
        }
        
        UUID medicId = oldPrescription.getMedic().getId();

        LOGGER.info("Creating new RequestPrescription for oldPrescriptionId: {}, patientId: {}", oldPrescriptionId, patientId);

        return requestPrescriptionDao.create(oldPrescriptionId, patientId, medicId, patientReason);
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<RequestPrescription> findAll(final RequestPrescriptionFilter filter) {
        if (filter == null) {
            throw new InvalidParameterException("Request prescription filter cannot be null");
        }

        final RequestPrescriptionFilter normalizedFilter = normalizeFilter(filter);

        LOGGER.info(
                "Finding paginated requestPrescriptions -  patientId: {}, medicId: {}, oldPrescriptionId: {},  page: {}, pageSize: {}",
                 normalizedFilter.getPatientId(),
                 normalizedFilter.getMedicId(),
                 normalizedFilter.getOldPrescriptionId(),
                 normalizedFilter.getPage(),
                 normalizedFilter.getPageSize());

        PaginatedResult<RequestPrescription> result = requestPrescriptionDao.findAll(
                normalizedFilter.getPatientId(),
                normalizedFilter.getMedicId(),
                normalizedFilter.getOldPrescriptionId(),
                normalizedFilter.getStatus(),
                normalizedFilter.getPage(),
                normalizedFilter.getPageSize()
        );
        LOGGER.info("Found {} requestPrescriptions", result.getItems().size());
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<RequestPrescription> findAll(UUID patientId, UUID medicId, UUID oldPrescriptionId, RequestPrescriptionStatus status, int page, int pageSize) {
        return findAll(new RequestPrescriptionFilter(patientId, medicId, oldPrescriptionId, status, page, pageSize));
    }

    private RequestPrescriptionFilter normalizeFilter(final RequestPrescriptionFilter filter) {
        int page = filter.getPage();
        int pageSize = filter.getPageSize();

        if (page < PaginationConstants.MIN_PAGE) {
            LOGGER.warn("Invalid page number {} provided, defaulting to {}", page, PaginationConstants.DEFAULT_PAGE);
            page = PaginationConstants.DEFAULT_PAGE;
        }
        if (pageSize < PaginationConstants.MIN_PAGE_SIZE || pageSize > PaginationConstants.MAX_PAGE_SIZE) {
            LOGGER.warn("Invalid page size {} provided, defaulting to {}", pageSize, PaginationConstants.DEFAULT_PAGE_SIZE);
            pageSize = PaginationConstants.DEFAULT_PAGE_SIZE;
        }

        return filter.withPagination(page, pageSize);
    }

    @Override
    public PaginatedResult<RequestPrescription> findApprovedAndRejectedPaginated(UUID patientId, UUID medicId, int page, int pageSize) {
        LOGGER.info(
                "Finding paginated pending requestPrescriptions -  patientId: {}, medicId: {},  page: {}, pageSize: {}",
                patientId, medicId, page, pageSize);

        if (page < 1) {
            LOGGER.warn("Invalid page number {} provided, defaulting to 1", page);
            page = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            LOGGER.warn("Invalid page size {} provided, defaulting to 10", pageSize);
            pageSize = 10;
        }

        PaginatedResult<RequestPrescription> result = requestPrescriptionDao.findApprovedAndRejectedPaginated(patientId, medicId, page, pageSize);
        LOGGER.info("Found {} requestPrescriptions", result.getItems().size());
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<RequestPrescription> findById(UUID id) {
        Optional<RequestPrescription> req = requestPrescriptionDao.findById(id);
        if(req.isPresent()){
            LOGGER.info("RequestPrescription found: {}", req.get().getId());
        } else {
            LOGGER.warn("RequestPrescription with id {} not found", id);
        }
        return req;
    }

    @Transactional
    @Override
    public RequestPrescription approve(UUID requestId, String description, String frequency, String doctorNotes, List<File> prescriptionFiles) {
        Optional<RequestPrescription> reqOpt = requestPrescriptionDao.findById(requestId);
        if (!reqOpt.isPresent()) {
            LOGGER.warn("RequestPrescription with id {} not found for approval", requestId);
            throw new RequestPrescriptionNotFoundException("Request not found");
        }
        RequestPrescription req = reqOpt.get();

        if (req.getStatus() != RequestPrescriptionStatus.PENDING) {
            LOGGER.warn("Attempted to approve a non-pending request with id {}", requestId);
            throw new ConflictException("Only pending requests can be approved");
        }

        Prescription newPrescription = prescriptionService.create(
                req.getPatient().getId(),
                req.getMedic().getId(),
                description,
                frequency,
                prescriptionFiles,
                /* appointmentId */ null
        );

        requestPrescriptionDao.approveRequest(requestId, newPrescription.getId(), doctorNotes);

        LOGGER.info("Request {} approved and new prescription {} created", requestId, newPrescription.getId());

        Optional<RequestPrescription> result = requestPrescriptionDao.findById(requestId);
        return result.orElse(null);
    }

    @Transactional
    @Override
    public void reject(UUID requestId, String doctorNotes) {
        Optional<RequestPrescription> reqOpt = requestPrescriptionDao.findById(requestId);
        if (!reqOpt.isPresent()) {
            LOGGER.warn("RequestPrescription with id {} not found for rejection", requestId);
            throw new RequestPrescriptionNotFoundException("RequestPrescription not found");
        }
        RequestPrescription req = reqOpt.get();

        if (req.getStatus() != RequestPrescriptionStatus.PENDING) {
            LOGGER.warn("Attempted to reject a non-pending request with id {}", requestId);
            throw new ConflictException("Only pending requests can be rejected");
        }

        requestPrescriptionDao.rejectRequest(requestId, doctorNotes);

        LOGGER.info("Request {} rejected. Notes: {}", requestId, doctorNotes);
    }


    @Transactional(readOnly = true)
    @Override
    public int countRequests(UUID patientId, UUID medicId, RequestPrescriptionStatus status) {
        if (patientId == null && medicId == null) {
            LOGGER.warn("Counting all requests without filters — consider adding at least one filter");
        }
        int count = requestPrescriptionDao.count(patientId, medicId, status);
        LOGGER.debug("Counted {} request(s) for patient: {}, medic: {}, status: {}",
                count, patientId, medicId, status);
        return count;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean hasPendingRequestForPrescription(UUID oldPrescriptionId, UUID patientId) {
        if (oldPrescriptionId == null || patientId == null) {
            LOGGER.warn("Checking pending request with null parameters - oldPrescriptionId: {}, patientId: {}", 
                    oldPrescriptionId, patientId);
            return false;
        }
        
        boolean hasPending = requestPrescriptionDao.existsPendingForPrescription(oldPrescriptionId, patientId);
        LOGGER.debug("Checked pending request for prescription {} by patient {}: {}", 
                oldPrescriptionId, patientId, hasPending);
        return hasPending;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean canMedicAccessByUsername(UUID requestId, String username) {
        if (requestId == null || username == null || username.isBlank()) {
            LOGGER.warn("Invalid parameters when checking medic access to request {}", requestId);
            return false;
        }

        Optional<RequestPrescription> requestOpt = requestPrescriptionDao.findById(requestId);
        if (!requestOpt.isPresent()) {
            LOGGER.debug("Request {} not found for medic access check", requestId);
            return false;
        }
        RequestPrescription request = requestOpt.get();

        boolean canAccess = request.getMedic().getEmail().equals(username);
        LOGGER.debug("Medic {} can access request {}: {}", username, requestId, canAccess);
        return canAccess;
    }

    @Transactional(readOnly = true)
    @Override
    public boolean canPatientAccessByUsername(UUID requestId, String username) {
        if (requestId == null || username == null || username.isBlank()) {
            LOGGER.warn("Invalid parameters when checking patient access to request {}", requestId);
            return false;
        }

        Optional<RequestPrescription> requestOpt = requestPrescriptionDao.findById(requestId);
        if (!requestOpt.isPresent()) {
            LOGGER.debug("Request {} not found for patient access check", requestId);
            return false;
        }
        RequestPrescription request = requestOpt.get();

        boolean canAccess = request.getPatient().getEmail().equals(username);
        LOGGER.debug("Patient {} can access request {}: {}", username, requestId, canAccess);
        return canAccess;
    }

}
