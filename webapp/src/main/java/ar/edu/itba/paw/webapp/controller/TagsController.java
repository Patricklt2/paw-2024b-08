package ar.edu.itba.paw.webapp.controller;

import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.dto.output.JsonTagDto;

@Component
@Path("tags")
public class TagsController {
    @Autowired
    private TagService ts;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/")
    @Produces(JsonTagDto.LIST_TYPE)
    public Response list(@DefaultValue("") @QueryParam("trending") String trending) {
        final var tags = ts.list(!trending.isEmpty());

        return Response.ok(JsonTagDto.page(tags, uriInfo))
                .cacheControl(new Cache().week())
                .build();
    }

    @GET
    @Path("/{tag}")
    @Produces(JsonTagDto.TYPE)
    public Response get(@PathParam("tag") String t) {
        final var tag = ts.getByName(t);

        return Response.ok(new JsonTagDto(tag, uriInfo))
                .cacheControl(new Cache().week())
                .build();
    }
}
