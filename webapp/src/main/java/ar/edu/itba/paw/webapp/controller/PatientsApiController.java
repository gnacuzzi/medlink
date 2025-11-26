package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.webapp.dto.PatientDto;
import org.springframework.stereotype.Controller;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Path("patients")
@Controller
public class PatientsApiController {

    @Context
    private UriInfo uriInfo;

    private final PatientService patientService;

    public PatientsApiController(final PatientService patientService) {
        this.patientService = patientService;
    }

    /**
     * GET /patients?page=1&pageSize=10
     */
    @GET
    public Response listPatients(@QueryParam("page") @DefaultValue("1") final int page,
                                 @QueryParam("pageSize") @DefaultValue("10") final int pageSize) {

        // No filtramos por ahora: affiliateNumber, idNumber, coverageName -> null
        final PaginatedResult<Patient> result =
                patientService.findAllPaginated(null, null, null, page, pageSize);

        if (result.isEmpty()) {
            return Response.noContent().build();
        }

        final List<PatientDto> dtos = result.getItems()
                .stream()
                .map(PatientDto.patientMapper(uriInfo))
                .toList();

        Response.ResponseBuilder rb = Response.ok(new GenericEntity<List<PatientDto>>(dtos) {});

        rb.header("X-Total-Count", result.getTotalItems());
        rb.header("X-Total-Pages", result.getTotalPages());
        rb.header("X-Current-Page", result.getCurrentPage());
        rb.header("X-Page-Size", result.getPageSize());

        if (result.hasPrevious()) {
            URI prevUri = uriInfo.getAbsolutePathBuilder()
                    .replaceQueryParam("page", result.getPreviousPage())
                    .replaceQueryParam("pageSize", result.getPageSize())
                    .build();
            rb.link(prevUri, "prev");
        }

        if (result.hasNext()) {
            URI nextUri = uriInfo.getAbsolutePathBuilder()
                    .replaceQueryParam("page", result.getNextPage())
                    .replaceQueryParam("pageSize", result.getPageSize())
                    .build();
            rb.link(nextUri, "next");
        }

        return rb.build();
    }

    /**
     * GET /patients/{id}
     * Devuelve un solo paciente por ID (UUID).
     */
    @GET
    @Path("{id}")
    public Response getPatient(@PathParam("id") final String id) {
        final UUID patientId;
        try {
            patientId = UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        final Optional<Patient> patientOptional = patientService.findById(patientId);

        if (patientOptional.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(PatientDto.fromPatient(patientOptional.get(), uriInfo)).build();
    }
}
