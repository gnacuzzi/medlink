package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateRequestPrescriptionCommand;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.interfaces.UpdateRequestPrescriptionCommand;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionFilter;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateRequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.RequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateRequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiCollectionResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiParameters;
import javax.ws.rs.PATCH;
import ar.edu.itba.paw.webapp.auth.ApiSecurityContext;
import org.springframework.stereotype.Controller;

import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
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
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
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
                                            @QueryParam("page") @DefaultValue(PaginationConstants.DEFAULT_PAGE_PARAM) final int page,
                                            @QueryParam("pageSize") @DefaultValue(PaginationConstants.DEFAULT_PAGE_SIZE_PARAM) final int pageSize) {
        final RequestPrescriptionFilter filter = buildFilter(patientId, medicId, oldPrescriptionId, status, page, pageSize);
        if (filter == null) {
            return ApiProblemResponses.response(400, "Invalid prescription request filters.", uriInfo);
        }

        final PaginatedResult<RequestPrescription> result = requestPrescriptionService.findAll(filter, ApiSecurityContext.actor());

        final List<RequestPrescriptionDto> body = result.getItems().stream()
                .map(request -> RequestPrescriptionDto.fromRequest(request, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<RequestPrescriptionDto>> entity = new GenericEntity<List<RequestPrescriptionDto>>(body) { };

        return ApiCollectionResponses.paginated(entity, result, uriInfo);
    }

    @GET
    @Path("{id}")
    public Response getPrescriptionRequest(@PathParam("id") final String id, @Context final Request request) {
        final Optional<RequestPrescription> requestOpt = findRequest(id, ApiSecurityContext.actor());
        if (!requestOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Prescription request not found.", uriInfo);
        }
        final RequestPrescription value = requestOpt.get();
        final EntityTag eTag = ApiCacheSupport.eTagOfLinkedDetail(value.getId(), value.getUpdatedAt());
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }
        return Response.ok(RequestPrescriptionDto.fromRequest(value, uriInfo))
                .tag(eTag).cacheControl(ApiCacheSupport.revalidate()).build();
    }

    @POST
    @Consumes({VndMediaType.PRESCRIPTION_REQUEST_V1, MediaType.APPLICATION_JSON})
    public Response createPrescriptionRequest(@NotNull @Valid final CreateRequestPrescriptionDto requestDto) {
        final RequestPrescription created = requestPrescriptionService.requestRefill(
                new CreateRequestPrescriptionCommand(
                        ApiParameters.requiredUuid(requestDto.getOldPrescriptionId(), "Invalid prescription id"),
                        requestDto.getPatientReason()),
                ApiSecurityContext.actor());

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
                                              @NotNull @Valid final UpdateRequestPrescriptionDto requestDto,
                                              @HeaderParam("If-Match") final String ifMatch) {
        final UUID requestId = ApiParameters.requiredUuid(id, "Invalid request id");
        final RequestPrescription updated = requestPrescriptionService.update(
                new UpdateRequestPrescriptionCommand(
                        requestId,
                        parseUpdateStatus(requestDto.getStatus()),
                        requestDto.getDescription(),
                        requestDto.getFrequency(),
                        requestDto.getDoctorNotes(),
                        ApiParameters.uuidList(requestDto.getFileIds(), "Invalid file id")),
                ApiSecurityContext.actor(),
                ApiCacheSupport.requireIfMatch(ifMatch, updatedAt -> ApiCacheSupport.eTagOfLinkedDetail(requestId, updatedAt)));

        return Response.ok(RequestPrescriptionDto.fromRequest(updated, uriInfo))
                .tag(ApiCacheSupport.eTagOfLinkedDetail(updated.getId(), updated.getUpdatedAt()))
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

    private Optional<RequestPrescription> findRequest(final String id, final AuthenticatedActor actor) {
        final UUID requestId = ApiParameters.optionalUuid(id);
        return requestId == null ? Optional.empty() : requestPrescriptionService.findById(requestId, actor);
    }

    private RequestPrescriptionFilter buildFilter(final String patientId,
                                                  final String medicId,
                                                  final String oldPrescriptionId,
                                                  final String status,
                                                  final int page,
                                                  final int pageSize) {
        final UUID patientUuid = ApiParameters.optionalUuid(patientId);
        final UUID medicUuid = ApiParameters.optionalUuid(medicId);
        final UUID oldPrescriptionUuid = ApiParameters.optionalUuid(oldPrescriptionId);
        final boolean completed = status != null && "COMPLETED".equalsIgnoreCase(status.trim());
        final RequestPrescriptionStatus requestStatus = completed ? null
                : ApiParameters.optionalEnum(status, RequestPrescriptionStatus.class);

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

    private RequestPrescriptionStatus parseUpdateStatus(final String value) {
        final RequestPrescriptionStatus status = ApiParameters.optionalEnum(value, RequestPrescriptionStatus.class);
        if (status != RequestPrescriptionStatus.APPROVED && status != RequestPrescriptionStatus.REJECTED) {
            throw new InvalidParameterException("Status must be APPROVED or REJECTED");
        }
        return status;
    }

}
