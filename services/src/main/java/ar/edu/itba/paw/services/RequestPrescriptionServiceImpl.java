package ar.edu.itba.paw.services;

import java.util.function.Predicate;
import ar.edu.itba.paw.model.exceptions.StaleResourceException;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.DataInconsistencyException;
import ar.edu.itba.paw.model.exceptions.FileNotFoundException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.PrescriptionNotFoundException;
import ar.edu.itba.paw.model.exceptions.RequestPrescriptionNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RequestPrescriptionServiceImpl implements RequestPrescriptionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestPrescriptionServiceImpl.class);

    private final RequestPrescriptionDao requestPrescriptionDao;

    private final PrescriptionService prescriptionService;

    private final FileService fileService;

    @Autowired
    public RequestPrescriptionServiceImpl(RequestPrescriptionDao requestPrescriptionDao,
                                          PrescriptionService prescriptionService,
                                          FileService fileService) {
        this.requestPrescriptionDao = requestPrescriptionDao;
        this.prescriptionService = prescriptionService;
        this.fileService = fileService;
    }

    @Transactional
    @Override
    public RequestPrescription requestRefill(final CreateRequestPrescriptionCommand command,
                                             final AuthenticatedActor actor) {
        if (command == null || command.getOldPrescriptionId() == null) {
            throw new InvalidParameterException("Prescription id is required");
        }
        requireRole(actor, AuthenticatedActor.Role.PATIENT);
        if (command.getPatientReason() == null || command.getPatientReason().trim().isEmpty()) {
            throw new InvalidParameterException("Patient reason is required");
        }

        final Prescription oldPrescription = prescriptionService.findById(command.getOldPrescriptionId())
                .orElseThrow(() -> new PrescriptionNotFoundException(
                        "Prescription not found with id: " + command.getOldPrescriptionId()));
        if (oldPrescription.getPatient() == null
                || !actor.getRoleId().equals(oldPrescription.getPatient().getId())) {
            throw new ForbiddenOperationException("The prescription does not belong to the authenticated patient");
        }
        if (oldPrescription.getMedic() == null || oldPrescription.getMedic().getId() == null) {
            throw new DataInconsistencyException("Prescription has no medic");
        }

        if (requestPrescriptionDao.existsPendingForPrescription(command.getOldPrescriptionId(), actor.getRoleId())) {
            throw new ConflictException("There is already a pending request for this prescription");
        }

        return requestPrescriptionDao.create(
                command.getOldPrescriptionId(),
                actor.getRoleId(),
                oldPrescription.getMedic().getId(),
                command.getPatientReason().trim());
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

        PaginatedResult<RequestPrescription> result = normalizedFilter.isCompleted()
                ? requestPrescriptionDao.findApprovedAndRejectedPaginated(
                        normalizedFilter.getPatientId(), normalizedFilter.getMedicId(),
                        normalizedFilter.getPage(), normalizedFilter.getPageSize())
                : requestPrescriptionDao.findAll(
                        normalizedFilter.getPatientId(),
                        normalizedFilter.getMedicId(),
                        normalizedFilter.getOldPrescriptionId(),
                        normalizedFilter.getStatus(),
                        normalizedFilter.getPage(),
                        normalizedFilter.getPageSize());
        LOGGER.info("Found {} requestPrescriptions", result.getItems().size());
        return result;
    }

    @Transactional(readOnly = true)
    @Override
    public PaginatedResult<RequestPrescription> findAll(final RequestPrescriptionFilter filter,
                                                         final AuthenticatedActor actor) {
        if (filter == null) {
            throw new InvalidParameterException("Request prescription filter cannot be null");
        }
        final UUID patientId = ClinicalDataAuthorization.scope(
                filter.getPatientId(), actor, AuthenticatedActor.Role.PATIENT);
        final UUID medicId = ClinicalDataAuthorization.scope(
                filter.getMedicId(), actor, AuthenticatedActor.Role.MEDIC);
        final RequestPrescriptionFilter scoped = filter.isCompleted()
                ? RequestPrescriptionFilter.completed(patientId, medicId, filter.getPage(), filter.getPageSize())
                : new RequestPrescriptionFilter(patientId, medicId, filter.getOldPrescriptionId(),
                        filter.getStatus(), filter.getPage(), filter.getPageSize());
        return findAll(scoped);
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

    @Transactional(readOnly = true)
    @Override
    public Optional<RequestPrescription> findById(final UUID id, final AuthenticatedActor actor) {
        ClinicalDataAuthorization.requireActor(actor);
        final Optional<RequestPrescription> request = findById(id);
        request.ifPresent(value -> ClinicalDataAuthorization.requireAccess(
                value.getPatient().getId(), value.getMedic().getId(), actor));
        return request;
    }

    @Transactional
    @Override
    public RequestPrescription update(final UpdateRequestPrescriptionCommand command, final AuthenticatedActor actor,
            final Predicate<LocalDateTime> versionMatches) {
        if (command == null || command.getRequestId() == null) {
            throw new InvalidParameterException("Request id is required");
        }
        requireRole(actor, AuthenticatedActor.Role.MEDIC);
        if (command.getStatus() != RequestPrescriptionStatus.APPROVED
                && command.getStatus() != RequestPrescriptionStatus.REJECTED) {
            throw new InvalidParameterException("Status must be APPROVED or REJECTED");
        }

        final RequestPrescription request = requestPrescriptionDao.findByIdForUpdate(command.getRequestId())
                .orElseThrow(() -> new RequestPrescriptionNotFoundException("Request not found"));
        if (request.getMedic() == null || !actor.getRoleId().equals(request.getMedic().getId())) {
            throw new ForbiddenOperationException("The request does not belong to the authenticated medic");
        }

        if (!versionMatches.test(request.getUpdatedAt())) {
            throw new StaleResourceException();
        }
        if (request.getStatus() != RequestPrescriptionStatus.PENDING) {
            throw new ConflictException("Only pending requests can be updated");
        }

        if (command.getStatus() == RequestPrescriptionStatus.APPROVED) {
            return approve(request, command);
        }
        return reject(request, command);
    }

    private RequestPrescription approve(final RequestPrescription request,
                                        final UpdateRequestPrescriptionCommand command) {
        if (isBlank(command.getDescription()) || isBlank(command.getFrequency())) {
            throw new InvalidParameterException("Description and frequency are required to approve a request");
        }
        if (request.getPatient() == null || request.getPatient().getId() == null) {
            throw new DataInconsistencyException("Request has no patient");
        }

        final List<File> prescriptionFiles = resolveCommandFiles(command.getFileIds());
        final Prescription newPrescription = prescriptionService.create(
                request.getPatient().getId(),
                request.getMedic().getId(),
                command.getDescription().trim(),
                command.getFrequency().trim(),
                prescriptionFiles,
                null);
        final RequestPrescription updated = requestPrescriptionDao.approveRequest(
                request.getId(), newPrescription.getId(), trimToNull(command.getDoctorNotes()));
        if (updated == null) {
            throw new DataInconsistencyException("Request disappeared while being approved");
        }
        fileService.discardStagedFiles(command.getFileIds());
        return updated;
    }

    private RequestPrescription reject(final RequestPrescription request,
                                       final UpdateRequestPrescriptionCommand command) {
        if (isBlank(command.getDoctorNotes())) {
            throw new InvalidParameterException("Doctor notes are required to reject a request");
        }
        final RequestPrescription updated = requestPrescriptionDao.rejectRequest(
                request.getId(), command.getDoctorNotes().trim());
        if (updated == null) {
            throw new DataInconsistencyException("Request disappeared while being rejected");
        }
        return updated;
    }

    private List<File> resolveCommandFiles(final List<UUID> fileIds) {
        final java.util.ArrayList<File> files = new java.util.ArrayList<>();
        for (final UUID fileId : fileIds) {
            if (fileId == null) {
                throw new InvalidParameterException("Invalid file id");
            }
            final File file = fileService.findById(fileId)
                    .orElseThrow(() -> new FileNotFoundException("File not found with id: " + fileId));
            files.add(new File(file.getFilename(), file.getFile()));
        }
        return files;
    }

    private void requireRole(final AuthenticatedActor actor, final AuthenticatedActor.Role role) {
        if (actor == null || actor.getRole() != role) {
            throw new ForbiddenOperationException();
        }
    }

    private String trimToNull(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private boolean isBlank(final String value) {
        return value == null || value.trim().isEmpty();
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
