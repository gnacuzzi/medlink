package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreatePrescriptionCommand;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.PrescriptionFilter;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreatePrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.PrescriptionDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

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
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Request;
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

@Path("prescriptions")
@Controller
@Produces({VndMediaType.PRESCRIPTION_V1, MediaType.APPLICATION_JSON})
public class PrescriptionResource {

    private final PrescriptionService prescriptionService;

    @Context
    private UriInfo uriInfo;

    public PrescriptionResource(final PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @GET
    public Response getPrescriptions(@QueryParam("appointmentId") final String appointmentId,
                                     @QueryParam("patientId") final String patientId,
                                     @QueryParam("medicId") final String medicId,
                                     @QueryParam("isBought") final Boolean isBought,
                                     @QueryParam("page") @DefaultValue("1") final int page,
                                     @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        final PrescriptionFilter filter = buildFilter(appointmentId, patientId, medicId, isBought, page, pageSize);
        if (filter == null) {
            return ApiProblemResponses.response(400, "Invalid prescription filters.", uriInfo);
        }

        final PaginatedResult<Prescription> result = prescriptionService.findAll(filter, currentActor());

        final List<PrescriptionDto> body = result.getItems().stream()
                .map(prescription -> PrescriptionDto.fromPrescription(prescription, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<PrescriptionDto>> entity = new GenericEntity<List<PrescriptionDto>>(body) { };

        final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                .header("X-Total-Count", result.getTotalItems());

        final String linkHeader = buildLinkHeader(result, appointmentId, patientId, medicId, isBought, filter.getPageSize());
        if (!linkHeader.isBlank()) {
            responseBuilder.header("Link", linkHeader);
        }

        return responseBuilder.build();
    }

    @GET
    @Path("{id}")
    public Response getPrescription(@PathParam("id") final String id,
                    @Context final Request request) {
        final Optional<Prescription> prescriptionOpt = findPrescription(id, currentActor());
        if (!prescriptionOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Prescription not found.", uriInfo);
        }
        final EntityTag eTag = ApiCacheSupport.eTagOf(prescriptionOpt.get().getId(), prescriptionOpt.get().getUpdatedAt());
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }

        return Response.ok(PrescriptionDto.fromPrescription(prescriptionOpt.get(), uriInfo))
                .tag(eTag)
                .cacheControl(ApiCacheSupport.revalidate())
                .build();
    }

    @POST
    @Consumes({VndMediaType.PRESCRIPTION_V1, MediaType.APPLICATION_JSON})
    public Response createPrescription(@NotNull @Valid final CreatePrescriptionDto requestDto) {
        final Prescription persisted = prescriptionService.create(toCreateCommand(requestDto), currentActor());

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("prescriptions")
                        .path(persisted.getId().toString())
                        .build())
                .entity(PrescriptionDto.fromPrescription(persisted, uriInfo))
                .build();
    }

    private Optional<Prescription> findPrescription(final String id, final AuthenticatedActor actor) {
        final UUID prescriptionId = parseUuidOrNull(id);
        return prescriptionId == null ? Optional.empty() : prescriptionService.findById(prescriptionId, actor);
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

    private CreatePrescriptionCommand toCreateCommand(final CreatePrescriptionDto requestDto) {
        return new CreatePrescriptionCommand(
                parseUuidOrNull(requestDto.getPatientId()),
                parseUuidOrNull(requestDto.getMedicId()),
                parseUuidOrNull(requestDto.getAppointmentId()),
                requestDto.getDescription(),
                requestDto.getFrequency(),
                parseUuidList(requestDto.getFileIds())
        );
    }

    private List<UUID> parseUuidList(final List<String> values) {
        if (values == null) {
            return java.util.Collections.emptyList();
        }
        return values.stream().map(value -> {
            final UUID id = parseUuidOrNull(value);
            if (id == null) {
                throw new InvalidParameterException("Invalid file id");
            }
            return id;
        }).collect(Collectors.toList());
    }

    private PrescriptionFilter buildFilter(final String appointmentId,
                                           final String patientId,
                                           final String medicId,
                                           final Boolean isBought,
                                           final int page,
                                           final int pageSize) {
        final UUID appointmentUuid = parseUuidOrNull(appointmentId);
        final UUID patientUuid = parseUuidOrNull(patientId);
        final UUID medicUuid = parseUuidOrNull(medicId);

        if ((appointmentId != null && appointmentUuid == null)
                || (patientId != null && patientUuid == null)
                || (medicId != null && medicUuid == null)) {
            return null;
        }

        return new PrescriptionFilter(appointmentUuid, patientUuid, medicUuid, isBought, page, pageSize);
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

    private String buildLinkHeader(final PaginatedResult<Prescription> result,
                                   final String appointmentId,
                                   final String patientId,
                                   final String medicId,
                                   final Boolean isBought,
                                   final int pageSize) {
        if (result.getTotalPages() == 0) {
            return formatLink(buildCollectionUri(1, pageSize, appointmentId, patientId, medicId, isBought), "self");
        }

        final StringBuilder linkHeader = new StringBuilder();
        appendLink(linkHeader, buildCollectionUri(result.getCurrentPage(), pageSize, appointmentId, patientId, medicId, isBought), "self");
        appendLink(linkHeader, buildCollectionUri(1, pageSize, appointmentId, patientId, medicId, isBought), "first");
        if (result.hasPrevious()) {
            appendLink(linkHeader, buildCollectionUri(result.getPreviousPage(), pageSize, appointmentId, patientId, medicId, isBought), "prev");
        }
        if (result.hasNext()) {
            appendLink(linkHeader, buildCollectionUri(result.getNextPage(), pageSize, appointmentId, patientId, medicId, isBought), "next");
        }
        appendLink(linkHeader, buildCollectionUri(result.getTotalPages(), pageSize, appointmentId, patientId, medicId, isBought), "last");
        return linkHeader.toString();
    }

    private URI buildCollectionUri(final int page,
                                   final int pageSize,
                                   final String appointmentId,
                                   final String patientId,
                                   final String medicId,
                                   final Boolean isBought) {
        final UriBuilder builder = uriInfo.getBaseUriBuilder()
                .path("prescriptions")
                .queryParam("page", page)
                .queryParam("pageSize", pageSize);
        if (appointmentId != null && !appointmentId.trim().isEmpty()) {
            builder.queryParam("appointmentId", appointmentId);
        }
        if (patientId != null && !patientId.trim().isEmpty()) {
            builder.queryParam("patientId", patientId);
        }
        if (medicId != null && !medicId.trim().isEmpty()) {
            builder.queryParam("medicId", medicId);
        }
        if (isBought != null) {
            builder.queryParam("isBought", isBought);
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
