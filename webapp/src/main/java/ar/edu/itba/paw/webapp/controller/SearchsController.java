package ar.edu.itba.paw.webapp.controller;

import java.net.URI;
import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.ws.rs.BeanParam;
import javax.ws.rs.DefaultValue;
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

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.Tag;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.services.TagService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.dto.input.PaginationDto;
import ar.edu.itba.paw.webapp.dto.output.JsonPaginationDto;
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
            @BeanParam PaginationDto page,
            @DefaultValue("") @QueryParam("search") String search,
            @QueryParam("filter") List<String> tl) {
        final List<Tag> tags = tagService.getTags(tl);

        if (search.isEmpty() && tags.isEmpty()) {
            throw new IllegalArgumentException("Search and tags cannot be empty");
        }

        final JsonPaginationDto.URIGenerator<UserThread> mapper = t -> uriInfo.getBaseUriBuilder()
                .path("threads")
                .path(t.getId().toString())
                .build();

        final Pagination<UserThread> threads;

        if (search.isEmpty()) {
            threads = ts.findByTagsPaginatedCreatedAtDesc(tags, page.getStart(), page.getLimit());
        } else {
            final List<UserThread> results;
            if (tags.isEmpty()) {
                results = ts.searchByText(search, true);
            } else {
                results = ts.searchByTextAndTags(search, tags, true);
            }

            threads = new Pagination<>(results, 0, results.size() + 1, results.size());
        }

        return Response.ok(new JsonPaginationDto<>(threads, mapper, uriInfo)).build();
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
