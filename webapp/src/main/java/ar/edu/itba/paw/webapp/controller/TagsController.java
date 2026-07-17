package ar.edu.itba.paw.webapp.controller;

import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Response;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.webapp.controller.cache.Cache;

@Component
@Path("tags")
public class TagsController {
    @Autowired
    private TagService ts;

    @GET
    @Path("/")
    @Produces("application/vnd.tag.list+json")
    public Response tags(@DefaultValue("") @QueryParam("trending") String trending) {
        final var tags = ts.list(!trending.isEmpty())
                .stream().map(Tag::getTag).toArray(String[]::new);
        return Response.ok(tags).cacheControl(new Cache().week()).build();
    }
}

// TODO should respond with [{"tag":"tag_x"},...,{..}] instead of ["tag_x",...]