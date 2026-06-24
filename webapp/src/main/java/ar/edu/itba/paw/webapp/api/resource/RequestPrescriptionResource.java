package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionFilter;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.handler.CreatePrescriptionRequestHandler;
import ar.edu.itba.paw.webapp.api.handler.UpdatePrescriptionRequestHandler;
import ar.edu.itba.paw.webapp.api.dto.CreateRequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.RequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateRequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.http.PATCH;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.validation.Valid;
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
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Path("prescription-requests")
@Controller
@Produces(MediaType.APPLICATION_JSON)
public class RequestPrescriptionResource {

    private final RequestPrescriptionService requestPrescriptionService;
    private final CreatePrescriptionRequestHandler createPrescriptionRequestHandler;
    private final UpdatePrescriptionRequestHandler updatePrescriptionRequestHandler;

    @Context
    private UriInfo uriInfo;

    public RequestPrescriptionResource(final RequestPrescriptionService requestPrescriptionService,
                                       final CreatePrescriptionRequestHandler createPrescriptionRequestHandler,
                                       final UpdatePrescriptionRequestHandler updatePrescriptionRequestHandler) {
        this.requestPrescriptionService = requestPrescriptionService;
        this.createPrescriptionRequestHandler = createPrescriptionRequestHandler;
        this.updatePrescriptionRequestHandler = updatePrescriptionRequestHandler;
    }

    @GET
    public Response getPrescriptionRequests(@QueryParam("patientId") final String patientId,
                                            @QueryParam("medicId") final String medicId,
                                            @QueryParam("oldPrescriptionId") final String oldPrescriptionId,
                                            @QueryParam("status") final String status,
                                            @QueryParam("page") @DefaultValue("1") final int page,
                                            @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        if (status != null && "COMPLETED".equalsIgnoreCase(status.trim())) {
            final UUID patientUuid = parseUuidOrNull(patientId);
            final UUID medicUuid = parseUuidOrNull(medicId);

            if ((patientId != null && patientUuid == null)
                    || (medicId != null && medicUuid == null)
                    || (oldPrescriptionId != null && !oldPrescriptionId.trim().isEmpty())) {
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            final PaginatedResult<RequestPrescription> result =
                    requestPrescriptionService.findApprovedAndRejectedPaginated(patientUuid, medicUuid, page, pageSize);

            final List<RequestPrescriptionDto> body = result.getItems().stream()
                    .map(request -> RequestPrescriptionDto.fromRequest(request, uriInfo))
                    .collect(Collectors.toList());
            final GenericEntity<List<RequestPrescriptionDto>> entity = new GenericEntity<List<RequestPrescriptionDto>>(body) { };

            final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                    .header("X-Total-Count", result.getTotalItems());

            final String linkHeader = buildLinkHeader(result, patientId, medicId, null, "COMPLETED", pageSize);
            if (!linkHeader.isBlank()) {
                responseBuilder.header("Link", linkHeader);
            }

            return responseBuilder.build();
        }

        final RequestPrescriptionFilter filter = buildFilter(patientId, medicId, oldPrescriptionId, status, page, pageSize);
        if (filter == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final PaginatedResult<RequestPrescription> result = requestPrescriptionService.findAll(filter);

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
        final Optional<RequestPrescription> requestOpt = findRequest(id);
        if (!requestOpt.isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(RequestPrescriptionDto.fromRequest(requestOpt.get(), uriInfo)).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createPrescriptionRequest(@Valid final CreateRequestPrescriptionDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        final RequestPrescription created;
        try {
            created = createPrescriptionRequestHandler.handle(requestDto, principal);
        } catch (CreatePrescriptionRequestHandler.ForbiddenOperationException e) {
            return Response.status(Response.Status.FORBIDDEN).build();
        }

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("prescription-requests")
                        .path(created.getId().toString())
                        .build())
                .entity(RequestPrescriptionDto.fromRequest(created, uriInfo))
                .build();
    }

    @PATCH
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updatePrescriptionRequest(@PathParam("id") final String id,
                                              @Valid final UpdateRequestPrescriptionDto requestDto) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final PawUserDetails principal = requirePrincipal(authentication);
        final RequestPrescription updated;
        try {
            updated = updatePrescriptionRequestHandler.handle(id, requestDto, principal);
        } catch (UpdatePrescriptionRequestHandler.ForbiddenOperationException e) {
            return Response.status(Response.Status.FORBIDDEN).build();
        } catch (UpdatePrescriptionRequestHandler.InvalidPayloadException e) {
            return Response.status(422).build();
        }

        return Response.ok(RequestPrescriptionDto.fromRequest(updated, uriInfo))
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

    private Optional<RequestPrescription> findRequest(final String id) {
        final UUID requestId = parseUuidOrNull(id);
        return requestId == null ? Optional.empty() : requestPrescriptionService.findById(requestId);
    }

    private PawUserDetails requirePrincipal(final Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        return (PawUserDetails) authentication.getPrincipal();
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
        final RequestPrescriptionStatus requestStatus = parseStatusOrNull(status);

        if ((patientId != null && patientUuid == null)
                || (medicId != null && medicUuid == null)
                || (oldPrescriptionId != null && oldPrescriptionUuid == null)
                || (status != null && requestStatus == null)) {
            return null;
        }

        return new RequestPrescriptionFilter(patientUuid, medicUuid, oldPrescriptionUuid, requestStatus, page, pageSize);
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
