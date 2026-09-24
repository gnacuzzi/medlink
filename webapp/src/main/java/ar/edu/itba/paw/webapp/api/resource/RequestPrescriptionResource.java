package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateRequestPrescriptionCommand;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.interfaces.UpdateRequestPrescriptionCommand;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionFilter;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateRequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.RequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateRequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import javax.ws.rs.PATCH;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("prescription-requests")
@Controller
@Produces({VndMediaType.PRESCRIPTION_REQUEST_V1, MediaType.APPLICATION_JSON})
public class RequestPrescriptionResource {

    private final RequestPrescriptionService requestPrescriptionService;

    @Context
    private UriInfo uriInfo;

    public RequestPrescriptionResource(final RequestPrescriptionService requestPrescriptionService) {
        this.requestPrescriptionService = requestPrescriptionService;
    }

    @GET
    public Response getPrescriptionRequests(@QueryParam("patientId") final String patientId,
                                            @QueryParam("medicId") final String medicId,
                                            @QueryParam("oldPrescriptionId") final String oldPrescriptionId,
                                            @QueryParam("status") final String status,
                                            @QueryParam("page") @DefaultValue("1") final int page,
                                            @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        final RequestPrescriptionFilter filter = buildFilter(patientId, medicId, oldPrescriptionId, status, page, pageSize);
        if (filter == null) {
            return ApiProblemResponses.response(400, "Invalid prescription request filters.", uriInfo);
        }

        final PaginatedResult<RequestPrescription> result = requestPrescriptionService.findAll(filter, currentActor());

        final List<RequestPrescriptionDto> body = result.getItems().stream()
                .map(request -> RequestPrescriptionDto.fromRequest(request, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<RequestPrescriptionDto>> entity = new GenericEntity<List<RequestPrescriptionDto>>(body) { };

        final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                .header("X-Total-Count", result.getTotalItems());

        final String linkHeader = buildLinkHeader(result, patientId, medicId, oldPrescriptionId, status, filter.getPageSize());
        if (!linkHeader.isBlank()) {
            responseBuilder.header("Link", linkHeader);
        }

        return responseBuilder.build();
    }

    @GET
    @Path("{id}")
    public Response getPrescriptionRequest(@PathParam("id") final String id) {
        final Optional<RequestPrescription> requestOpt = findRequest(id, currentActor());
        if (!requestOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Prescription request not found.", uriInfo);
        }
        return Response.ok(RequestPrescriptionDto.fromRequest(requestOpt.get(), uriInfo)).build();
    }

    @POST
    @Consumes({VndMediaType.PRESCRIPTION_REQUEST_V1, MediaType.APPLICATION_JSON})
    public Response createPrescriptionRequest(@NotNull @Valid final CreateRequestPrescriptionDto requestDto) {
        final RequestPrescription created = requestPrescriptionService.requestRefill(
                new CreateRequestPrescriptionCommand(
                        parseRequiredUuid(requestDto.getOldPrescriptionId(), "Invalid prescription id"),
                        requestDto.getPatientReason()),
                currentActor());

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("prescription-requests")
                        .path(created.getId().toString())
                        .build())
                .entity(RequestPrescriptionDto.fromRequest(created, uriInfo))
                .build();
    }

    @PATCH
    @Path("{id}")
    @Consumes({VndMediaType.PRESCRIPTION_REQUEST_V1, MediaType.APPLICATION_JSON})
    public Response updatePrescriptionRequest(@PathParam("id") final String id,
                                              @NotNull @Valid final UpdateRequestPrescriptionDto requestDto) {
        final RequestPrescription updated = requestPrescriptionService.update(
                new UpdateRequestPrescriptionCommand(
                        parseRequiredUuid(id, "Invalid request id"),
                        parseUpdateStatus(requestDto.getStatus()),
                        requestDto.getDescription(),
                        requestDto.getFrequency(),
                        requestDto.getDoctorNotes(),
                        parseUuidList(requestDto.getFileIds())),
                currentActor());

        return Response.ok(RequestPrescriptionDto.fromRequest(updated, uriInfo))
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

    private Optional<RequestPrescription> findRequest(final String id, final AuthenticatedActor actor) {
        final UUID requestId = parseUuidOrNull(id);
        return requestId == null ? Optional.empty() : requestPrescriptionService.findById(requestId, actor);
    }

    private AuthenticatedActor currentActor() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        final PawUserDetails principal = (PawUserDetails) authentication.getPrincipal();
        if (principal.isMedic()) {
            return new AuthenticatedActor(principal.getRoleId(), AuthenticatedActor.Role.MEDIC);
        }
        if (principal.isPatient()) {
            return new AuthenticatedActor(principal.getRoleId(), AuthenticatedActor.Role.PATIENT);
        }
        throw new ar.edu.itba.paw.model.exceptions.ForbiddenOperationException();
    }

    private RequestPrescriptionFilter buildFilter(final String patientId,
                                                  final String medicId,
                                                  final String oldPrescriptionId,
                                                  final String status,
                                                  final int page,
                                                  final int pageSize) {
        final UUID patientUuid = parseUuidOrNull(patientId);
        final UUID medicUuid = parseUuidOrNull(medicId);
        final UUID oldPrescriptionUuid = parseUuidOrNull(oldPrescriptionId);
        final boolean completed = status != null && "COMPLETED".equalsIgnoreCase(status.trim());
        final RequestPrescriptionStatus requestStatus = completed ? null : parseStatusOrNull(status);

        if ((patientId != null && patientUuid == null)
                || (medicId != null && medicUuid == null)
                || (oldPrescriptionId != null && oldPrescriptionUuid == null)
                || (status != null && requestStatus == null && !completed)
                || (completed && oldPrescriptionUuid != null)) {
            return null;
        }

        return completed
                ? RequestPrescriptionFilter.completed(patientUuid, medicUuid, page, pageSize)
                : new RequestPrescriptionFilter(
                        patientUuid, medicUuid, oldPrescriptionUuid, requestStatus, page, pageSize);
    }

    private UUID parseRequiredUuid(final String value, final String message) {
        final UUID id = parseUuidOrNull(value);
        if (id == null) {
            throw new InvalidParameterException(message);
        }
        return id;
    }

    private List<UUID> parseUuidList(final List<String> values) {
        if (values == null) {
            return java.util.Collections.emptyList();
        }
        return values.stream()
                .map(value -> parseRequiredUuid(value, "Invalid file id"))
                .collect(Collectors.toList());
    }

    private RequestPrescriptionStatus parseUpdateStatus(final String value) {
        final RequestPrescriptionStatus status = parseStatusOrNull(value);
        if (status != RequestPrescriptionStatus.APPROVED && status != RequestPrescriptionStatus.REJECTED) {
            throw new InvalidParameterException("Status must be APPROVED or REJECTED");
        }
        return status;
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

    private String buildLinkHeader(final PaginatedResult<RequestPrescription> result,
                                   final String patientId,
                                   final String medicId,
                                   final String oldPrescriptionId,
                                   final String status,
                                   final int pageSize) {
        if (result.getTotalPages() == 0) {
            return formatLink(buildCollectionUri(1, pageSize, patientId, medicId, oldPrescriptionId, status), "self");
        }

        final StringBuilder linkHeader = new StringBuilder();
        appendLink(linkHeader, buildCollectionUri(result.getCurrentPage(), pageSize, patientId, medicId, oldPrescriptionId, status), "self");
        appendLink(linkHeader, buildCollectionUri(1, pageSize, patientId, medicId, oldPrescriptionId, status), "first");
        if (result.hasPrevious()) {
            appendLink(linkHeader, buildCollectionUri(result.getPreviousPage(), pageSize, patientId, medicId, oldPrescriptionId, status), "prev");
        }
        if (result.hasNext()) {
            appendLink(linkHeader, buildCollectionUri(result.getNextPage(), pageSize, patientId, medicId, oldPrescriptionId, status), "next");
        }
        appendLink(linkHeader, buildCollectionUri(result.getTotalPages(), pageSize, patientId, medicId, oldPrescriptionId, status), "last");
        return linkHeader.toString();
    }

    private URI buildCollectionUri(final int page,
                                   final int pageSize,
                                   final String patientId,
                                   final String medicId,
                                   final String oldPrescriptionId,
                                   final String status) {
        final UriBuilder builder = uriInfo.getBaseUriBuilder()
                .path("prescription-requests")
                .queryParam("page", page)
                .queryParam("pageSize", pageSize);
        if (patientId != null && !patientId.trim().isEmpty()) {
            builder.queryParam("patientId", patientId);
        }
        if (medicId != null && !medicId.trim().isEmpty()) {
            builder.queryParam("medicId", medicId);
        }
        if (oldPrescriptionId != null && !oldPrescriptionId.trim().isEmpty()) {
            builder.queryParam("oldPrescriptionId", oldPrescriptionId);
        }
        if (status != null && !status.trim().isEmpty()) {
            builder.queryParam("status", status);
        }
        return builder.build();
    }

    private void appendLink(final StringBuilder builder, final URI uri, final String rel) {
        if (builder.length() > 0) {
            builder.append(", ");
        }
        builder.append(formatLink(uri, rel));
    }

    private String formatLink(final URI uri, final String rel) {
        return "<" + uri + ">; rel=\"" + rel + "\"";
    }
}
