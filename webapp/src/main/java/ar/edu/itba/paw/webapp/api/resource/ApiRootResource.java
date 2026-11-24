package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.webapp.api.dto.ApiDescriptorDto;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import org.springframework.stereotype.Controller;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

@Path("/")
@Controller
@Produces({VndMediaType.API_V1, MediaType.APPLICATION_JSON})
public class ApiRootResource {

    @Context
    private UriInfo uriInfo;

    @GET
    public Response getDescriptor() {
        return Response.ok(ApiDescriptorDto.fromUriInfo(uriInfo)).build();
    }
}
