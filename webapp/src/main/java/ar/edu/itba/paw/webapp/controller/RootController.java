package ar.edu.itba.paw.webapp.controller;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.springframework.stereotype.Component;

import ar.edu.itba.paw.webapp.dto.output.JsonRootDto;

@Component
@Path("/")
public class RootController {
    @Context
    private UriInfo uriInfo;

    @GET
    @Produces(JsonRootDto.TYPE)
    public Response root() {
        return Response.ok(new JsonRootDto(uriInfo)).build();
    }
}
