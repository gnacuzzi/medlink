package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreatePrescriptionCommand;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.PaginationConstants;
import ar.edu.itba.paw.webapp.api.provider.ApiCacheSupport;
import ar.edu.itba.paw.webapp.api.provider.ApiCollectionResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiParameters;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.PrescriptionFilter;
import ar.edu.itba.paw.webapp.api.dto.CreatePrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.PrescriptionDto;
import ar.edu.itba.paw.webapp.auth.ApiSecurityContext;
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
import javax.ws.rs.core.UriInfo;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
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
                                     @QueryParam("page") @DefaultValue(PaginationConstants.DEFAULT_PAGE_PARAM) final int page,
                                     @QueryParam("pageSize") @DefaultValue(PaginationConstants.DEFAULT_PAGE_SIZE_PARAM) final int pageSize) {
        final PrescriptionFilter filter = buildFilter(appointmentId, patientId, medicId, isBought, page, pageSize);
        if (filter == null) {
            return ApiProblemResponses.response(400, "Invalid prescription filters.", uriInfo);
        }

        final PaginatedResult<Prescription> result = prescriptionService.findAll(filter, ApiSecurityContext.actor());

        final List<PrescriptionDto> body = result.getItems().stream()
                .map(prescription -> PrescriptionDto.fromPrescription(prescription, uriInfo))
                .collect(Collectors.toList());
        final GenericEntity<List<PrescriptionDto>> entity = new GenericEntity<List<PrescriptionDto>>(body) { };

        return ApiCollectionResponses.paginated(entity, result, uriInfo);
    }

    @GET
    @Path("{id}")
    public Response getPrescription(@PathParam("id") final String id,
                    @Context final Request request) {
        final Optional<Prescription> prescriptionOpt = findPrescription(id, ApiSecurityContext.actor());
        if (!prescriptionOpt.isPresent()) {
            return ApiProblemResponses.response(404, "Prescription not found.", uriInfo);
        }
        final EntityTag eTag = ApiCacheSupport.eTagOfLinkedDetail(prescriptionOpt.get().getId(), prescriptionOpt.get().getUpdatedAt());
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
        final Prescription persisted = prescriptionService.create(toCreateCommand(requestDto), ApiSecurityContext.actor());

        return Response.created(uriInfo.getBaseUriBuilder()
                        .path("prescriptions")
                        .path(persisted.getId().toString())
                        .build())
                .entity(PrescriptionDto.fromPrescription(persisted, uriInfo))
                .build();
    }

    private Optional<Prescription> findPrescription(final String id, final AuthenticatedActor actor) {
        final UUID prescriptionId = ApiParameters.optionalUuid(id);
        return prescriptionId == null ? Optional.empty() : prescriptionService.findById(prescriptionId, actor);
    }

    private CreatePrescriptionCommand toCreateCommand(final CreatePrescriptionDto requestDto) {
        return new CreatePrescriptionCommand(
                ApiParameters.optionalUuid(requestDto.getPatientId()),
                ApiParameters.optionalUuid(requestDto.getMedicId()),
                ApiParameters.optionalUuid(requestDto.getAppointmentId()),
                requestDto.getDescription(),
                requestDto.getFrequency(),
                ApiParameters.uuidList(requestDto.getFileIds(), "Invalid file id")
        );
    }

    private PrescriptionFilter buildFilter(final String appointmentId,
                                           final String patientId,
                                           final String medicId,
                                           final Boolean isBought,
                                           final int page,
                                           final int pageSize) {
        final UUID appointmentUuid = ApiParameters.optionalUuid(appointmentId);
        final UUID patientUuid = ApiParameters.optionalUuid(patientId);
        final UUID medicUuid = ApiParameters.optionalUuid(medicId);

        if ((appointmentId != null && appointmentUuid == null)
                || (patientId != null && patientUuid == null)
                || (medicId != null && medicUuid == null)) {
            return null;
        }

        return new PrescriptionFilter(appointmentUuid, patientUuid, medicUuid, isBought, page, pageSize);
    }

}
