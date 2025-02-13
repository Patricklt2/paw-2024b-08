package ar.edu.itba.paw.webapp.controller;

import java.net.URI;
import java.util.List;
import java.util.function.Function;

import javax.validation.constraints.NotBlank;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.dto.output.JsonUriArrayDto;

@Component
@Path("search")
public class SearchsController {
    @Autowired
    private UserThreadService ts;

    @Autowired
    private UserService us;

    @Autowired
    private TagService tagService;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/threads")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response threads(
            @NotBlank @QueryParam("search") String search,
            @QueryParam("tags") List<String> tags) {
        final List<Tag> tl = tagService.getTags(tags);

        final Function<UserThread, URI> mapper = t -> uriInfo.getBaseUriBuilder()
                .path("threads")
                .path(t.getId().toString())
                .build();

        final List<URI> threads;

        if (tl.isEmpty()) {
            threads = ts.searchByText(search, true)
                    .stream()
                    .map(mapper)
                    .toList();
        } else {
            threads = ts.searchByTextAndTags(search, tl, true)
                    .stream()
                    .map(mapper)
                    .toList();
        }

        return Response.ok(new JsonUriArrayDto(threads)).build();
    }

    @GET
    @Path("/users")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response users(@NotBlank @QueryParam("search") String search) {
        final List<User> users = us.searchUsersByText(search);
        final List<URI> uris = users.stream()
                .map(u -> uriInfo.getBaseUriBuilder().path("users").path(u.getUsername()).build())
                .toList();

        return Response.ok(new JsonUriArrayDto(uris)).build();
    }
}
