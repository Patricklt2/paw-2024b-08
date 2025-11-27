package ar.edu.itba.paw.webapp.controller;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;

import org.springframework.stereotype.Component;

@Component
public class RootController {
    @GET
    @Path("/")
    public Response root() {
        return Response.noContent().build();
    }
}
