package ar.edu.itba.paw.webapp.controller;

import java.util.List;

import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Response;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.dto.output.JsonStringArrayDto;

@Component
@Path("tags")
public class TagsController {
    @Autowired
    private TagService ts;

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response tags(@DefaultValue("") @QueryParam("trending") String trending) {
        final List<String> tags = (trending.isEmpty() ? ts.getAll() : ts.getTrending())
                .stream().map(Tag::getTag).toList();
        return Response.ok(new JsonStringArrayDto(tags)).cacheControl(new Cache().week()).build();
    }
}
