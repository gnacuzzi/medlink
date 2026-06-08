package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.UpdateRequestPrescriptionDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class UpdatePrescriptionRequestHandler {

    private final RequestPrescriptionService requestPrescriptionService;
    private final FileService fileService;

    public UpdatePrescriptionRequestHandler(final RequestPrescriptionService requestPrescriptionService,
                                            final FileService fileService) {
        this.requestPrescriptionService = requestPrescriptionService;
        this.fileService = fileService;
    }

    public RequestPrescription handle(final String id,
                                      final UpdateRequestPrescriptionDto requestDto,
                                      final PawUserDetails principal) {
        if (principal == null || !principal.isMedic()) {
            throw new ForbiddenOperationException();
        }

        final UUID requestId = parseUuidOrNull(id);
        if (requestId == null) {
            throw new InvalidParameterException("Invalid request id");
        }

        final RequestPrescriptionStatus newStatus = parseStatusOrNull(requestDto.getStatus());
        if (newStatus == null) {
            throw new InvalidParameterException("Invalid request status");
        }

        if (newStatus == RequestPrescriptionStatus.APPROVED) {
            if (!requestDto.hasApprovalPayload()) {
                throw new InvalidPayloadException();
            }

            return requestPrescriptionService.approve(
                    requestId,
                    requestDto.getDescription().trim(),
                    requestDto.getFrequency().trim(),
                    trimToNull(requestDto.getDoctorNotes()),
                    resolveFiles(requestDto.getFileIds())
            );
        }

        if (newStatus == RequestPrescriptionStatus.REJECTED) {
            if (!requestDto.hasRejectionPayload()) {
                throw new InvalidPayloadException();
            }

            requestPrescriptionService.reject(requestId, requestDto.getDoctorNotes().trim());
            return requestPrescriptionService.findById(requestId)
                    .orElseThrow(() -> new InvalidParameterException("Request not found"));
        }

        throw new InvalidParameterException("Unsupported request status");
    }

    private List<File> resolveFiles(final List<String> fileIds) {
        if (fileIds == null || fileIds.isEmpty()) {
            return Collections.emptyList();
        }

        return fileIds.stream()
                .map(this::parseUuidOrNull)
                .map(fileId -> {
                    if (fileId == null) {
                        throw new InvalidParameterException("Invalid file id");
                    }
                    return fileService.findById(fileId)
                            .orElseThrow(() -> new InvalidParameterException("File not found"));
                })
                .collect(Collectors.toList());
    }

    private UUID parseUuidOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private RequestPrescriptionStatus parseStatusOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return RequestPrescriptionStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String trimToNull(final String value) {
        if (value == null) {
            return null;
        }
        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static class ForbiddenOperationException extends RuntimeException {
    }

    public static class InvalidPayloadException extends RuntimeException {
    }
}
