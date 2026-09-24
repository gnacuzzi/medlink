package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateMedicCommand;
import ar.edu.itba.paw.interfaces.UpdateMedicCommand;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.MedicFilter;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.dto.CreateMedicDto;
import ar.edu.itba.paw.webapp.api.dto.MedicDto;
import ar.edu.itba.paw.webapp.api.dto.MedicSummaryDto;
import ar.edu.itba.paw.webapp.api.dto.MedicStatsDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateMedicDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PATCH;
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

@Path("medics")
@Controller
@Produces({VndMediaType.MEDIC_V1, MediaType.APPLICATION_JSON})
public class MedicResource {

    private final MedicService medicService;
    private final AppointmentService appointmentService;

    @Context
    private UriInfo uriInfo;

    public MedicResource(final MedicService medicService,
                         final AppointmentService appointmentService) {
        this.medicService = medicService;
        this.appointmentService = appointmentService;
    }

    @GET
    public Response getMedics(@QueryParam("patientId") final String patientId,
                              @QueryParam("specialty") final String specialty,
                              @QueryParam("licenseNumber") final String licenseNumber,
                              @QueryParam("page") @DefaultValue("1") final int page,
                              @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {
        final MedicFilter filter = buildFilter(patientId, specialty, licenseNumber, page, pageSize);
        if (filter == null) {
            return ApiProblemResponses.response(400, "Invalid medic filters.", uriInfo);
        }

        final PaginatedResult<Medic> result = filter.getPatientId() == null
                ? medicService.findAll(filter)
                : appointmentService.findMedicsByPatient(
                        filter.getPatientId(),
                        filter.getSpecialty(),
                        filter.getLicenseNumber(),
                        filter.getPage(),
                        filter.getPageSize()
                );

        final List<MedicSummaryDto> body = result.getItems().stream()
                .map(medic -> MedicSummaryDto.fromMedic(medic, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<MedicSummaryDto>> entity = new GenericEntity<List<MedicSummaryDto>>(body) { };

        final Response.ResponseBuilder responseBuilder = Response.ok(entity)
                .header("X-Total-Count", result.getTotalItems());

        final String linkHeader = buildLinkHeader(result, patientId, specialty, licenseNumber, filter.getPageSize());
        if (!linkHeader.isBlank()) {
            responseBuilder.header("Link", linkHeader);
        }

        return responseBuilder.build();
    }

    @GET
    @Path("{id}")
    public Response getMedic(@PathParam("id") final String id,
                    @Context final Request request) {
        final Optional<Medic> medicOpt = findMedic(id);

        if (!medicOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Medic not found.", uriInfo);
        }

        final EntityTag eTag = ApiCacheSupport.eTagOf(medicOpt.get().getId(), medicOpt.get().getUpdatedAt());
        final Response.ResponseBuilder notModified = ApiCacheSupport.preconditions(request, eTag);
        if (notModified != null) {
            return notModified.build();
        }

        return Response.ok(MedicDto.fromMedic(medicOpt.get(), uriInfo))
                .tag(eTag)
                .cacheControl(ApiCacheSupport.revalidate())
                .build();
    }

    @POST
    @Consumes({VndMediaType.MEDIC_V1, MediaType.APPLICATION_JSON})
    public Response createMedic(@NotNull @Valid final CreateMedicDto requestDto) {
        final Medic persisted = medicService.create(toCreateCommand(requestDto));

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("medics")
                        .path(persisted.getId().toString())
                        .build())
                .entity(MedicDto.fromMedic(persisted, uriInfo))
                .build();
    }

    @PATCH
    @Path("{id}")
    @Consumes({VndMediaType.MEDIC_V1, MediaType.APPLICATION_JSON})
    public Response updateMedic(@PathParam("id") final String id,
                                @NotNull @Valid final UpdateMedicDto requestDto) {
        final UUID medicId = parseUuidOrNull(id);
        if (medicId == null) {
            throw new InvalidParameterException("Invalid medic id");
        }
        final Medic updated = medicService.update(toUpdateCommand(medicId, requestDto), currentActor());
        return Response.ok(MedicDto.fromMedic(updated, uriInfo)).build();
    }

    @GET
    @Path("{id}/stats")
    public Response getMedicStats(@PathParam("id") final String id) {
        final UUID medicId = parseUuidOrNull(id);
        if (medicId == null) {
            throw new InvalidParameterException("Invalid medic id");
        }
        return Response.ok(MedicStatsDto.fromStats(id, medicService.getStats(medicId), uriInfo)).build();
    }

    private Optional<Medic> findMedic(final String id) {
        final UUID medicId = parseUuidOrNull(id);
        if (medicId == null) {
            return Optional.empty();
        }
        return medicService.findById(medicId);
    }

    private AuthenticatedActor currentActor() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        final PawUserDetails principal = (PawUserDetails) authentication.getPrincipal();
        if (!principal.isMedic()) {
            throw new ar.edu.itba.paw.model.exceptions.ForbiddenOperationException();
        }
        return new AuthenticatedActor(principal.getRoleId(), AuthenticatedActor.Role.MEDIC);
    }

    private CreateMedicCommand toCreateCommand(final CreateMedicDto dto) {
        return new CreateMedicCommand(dto.getIdNumber(), dto.getFirstName(), dto.getLastName(), dto.getDateOfBirth(),
                dto.getEmail(), dto.getMobile(), dto.getLicenseNumber(), dto.getSpecialty(), dto.getPassword(),
                dto.getName(), dto.getAddress(), dto.getCity(), dto.getPostalCode(), dto.getCountry(), "es",
                dto.getAppointmentDurationMinutes());
    }

    private UpdateMedicCommand toUpdateCommand(final UUID medicId, final UpdateMedicDto dto) {
        return new UpdateMedicCommand(medicId, dto.getFirstName(), dto.getLastName(), dto.getEmail(), dto.getMobile(),
                dto.getLocale(), dto.getSpecialty(), dto.getLicenseNumber(), dto.getName(), dto.getAddress(),
                dto.getCity(), dto.getPostalCode(), dto.getCountry(), dto.getAppointmentDurationMinutes());
    }

    private MedicFilter buildFilter(final String patientId,
                                    final String specialty,
                                    final String licenseNumber,
                                    final int page,
                                    final int pageSize) {
        final UUID patientUuid = parseUuidOrNull(patientId);
        if (patientId != null && patientUuid == null) {
            return null;
        }
        return new MedicFilter(patientUuid, specialty, licenseNumber, page, pageSize);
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

    private String buildLinkHeader(final PaginatedResult<Medic> result,
                                   final String patientId,
                                   final String specialty,
                                   final String licenseNumber,
                                   final int pageSize) {
        if (result.getTotalPages() == 0) {
            return formatLink(buildCollectionUri(1, pageSize, patientId, specialty, licenseNumber), "self");
        }

        final StringBuilder linkHeader = new StringBuilder();
        appendLink(linkHeader, buildCollectionUri(result.getCurrentPage(), pageSize, patientId, specialty, licenseNumber), "self");
        appendLink(linkHeader, buildCollectionUri(1, pageSize, patientId, specialty, licenseNumber), "first");

        if (result.hasPrevious()) {
            appendLink(linkHeader, buildCollectionUri(result.getPreviousPage(), pageSize, patientId, specialty, licenseNumber), "prev");
        }

        if (result.hasNext()) {
            appendLink(linkHeader, buildCollectionUri(result.getNextPage(), pageSize, patientId, specialty, licenseNumber), "next");
        }

        appendLink(linkHeader, buildCollectionUri(result.getTotalPages(), pageSize, patientId, specialty, licenseNumber), "last");
        return linkHeader.toString();
    }

    private URI buildCollectionUri(final int page,
                                   final int pageSize,
                                   final String patientId,
                                   final String specialty,
                                   final String licenseNumber) {
        final UriBuilder builder = uriInfo.getBaseUriBuilder()
                .path("medics")
                .queryParam("page", page)
                .queryParam("pageSize", pageSize);

        if (patientId != null && !patientId.trim().isEmpty()) {
            builder.queryParam("patientId", patientId);
        }
        if (specialty != null && !specialty.trim().isEmpty()) {
            builder.queryParam("specialty", specialty);
        }
        if (licenseNumber != null && !licenseNumber.trim().isEmpty()) {
            builder.queryParam("licenseNumber", licenseNumber);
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
