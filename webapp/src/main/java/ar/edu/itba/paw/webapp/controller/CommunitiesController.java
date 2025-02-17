package ar.edu.itba.paw.webapp.controller;

import java.net.URI;

import javax.validation.Valid;
import javax.ws.rs.BeanParam;
import javax.ws.rs.DELETE;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Community;
import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.UserArticle;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.models.exceptions.UserExistsException;
import ar.edu.itba.paw.services.CommunityService;
import ar.edu.itba.paw.services.UserArticleService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.dto.input.CommunityDto;
import ar.edu.itba.paw.webapp.dto.input.PaginationDto;
import ar.edu.itba.paw.webapp.dto.output.JsonCommunityDto;
import ar.edu.itba.paw.webapp.dto.output.JsonCommunityMetaDto;
import ar.edu.itba.paw.webapp.dto.output.JsonPaginationDto;

@Component
@Path("communities")
public class CommunitiesController {
    @Autowired
    private CommunityService cs;

    @Autowired
    private UserThreadService ts;

    @Autowired
    private UserArticleService as;

    @Autowired
    private UserService us;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response list(@BeanParam @Valid PaginationDto page) {
        final Pagination<Community> community = cs.getAllCommunitiesPaginated(page.getStart(), page.getLimit());

        final JsonPaginationDto.URIGenerator<Community> generator = c -> uriInfo.getAbsolutePathBuilder()
                .path(c.getCommunity())
                .build();

        return Response.ok(new JsonPaginationDto<>(community, generator, uriInfo)).cacheControl(new Cache().day())
                .build();
    }

    @GET
    @Path("/{name}")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response get(@PathParam("name") final String name) {
        final Community community = cs.findByName(name);

        if (community == null || community.isClosed()) {
            throw new NotFoundException("Community");
        }

        return Response.ok(new JsonCommunityDto(community, uriInfo)).cacheControl(new Cache().day()).build();
    }

    @POST
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response create(@BeanParam @Valid final CommunityDto form) {
        if (cs.findByName(form.getName()) != null) {
            // TODO: Create a custom CommunityExistsException that is thrown by the service
            throw new UserExistsException(null);
        }

        final Community community = cs.create(
                us.getCurrentUser(),
                form.getName(),
                form.getImage(),
                form.getTags(),
                form.getDescription());

        final URI uri = uriInfo.getAbsolutePathBuilder().path(community.getCommunity()).build();

        return Response.created(uri).build();
    }

    @DELETE
    @Path("/{name}")
    public Response delete(@PathParam("name") final String name) {
        final Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        cs.closeCommunity(community);

        return Response.noContent().build();
    }

    @GET
    @Path("/{name}/metadata")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response meta(@PathParam("name") final String name) {
        final Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        return Response.ok(new JsonCommunityMetaDto(community)).cacheControl(new Cache().minute()).build();
    }

    @GET
    @Path("/{name}/threads")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response threads(
            @PathParam("name") final String name,
            @BeanParam @Valid final PaginationDto page,
            @DefaultValue("_") @QueryParam("order") final String order) {
        final Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        final Pagination<UserThread> threads = switch (order) {
            case "newer" -> ts.getByCommunityPaginatedCreatedAtDesc(page.getStart(), page.getLimit(), community);
            case "older" -> ts.getByCommunityPaginatedCreatedAtAsc(page.getStart(), page.getLimit(), community);
            case "most_answers" ->
                ts.getByCommunityPaginatedAnswerCountDesc(page.getStart(), page.getLimit(), community);
            case "least_answers" ->
                ts.getByCommunityPaginatedAnswerCountAsc(page.getStart(), page.getLimit(), community);
            default -> ts.getByCommunityPaginatedTrending(page.getStart(), page.getLimit(), community);
        };

        final JsonPaginationDto.URIGenerator<UserThread> generator = t -> uriInfo.getBaseUriBuilder()
                .path("threads")
                .path(t.getId().toString())
                .build();

        return Response.ok(new JsonPaginationDto<>(threads, generator, uriInfo)).build();
    }

    @GET
    @Path("/{name}/articles")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response articles(
            @PathParam("name") final String name,
            @BeanParam @Valid final PaginationDto page,
            @DefaultValue("_") @QueryParam("order") final String order) {
        final Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        final Pagination<UserArticle> articles = switch (order) {
            case "older" -> as.getByCommunityPaginatedCreatedAtAsc(community, page.getStart(), page.getLimit());
            default -> as.getByCommunityPaginatedCreatedAtDesc(community, page.getStart(), page.getLimit());
        };

        final JsonPaginationDto.URIGenerator<UserArticle> generator = t -> uriInfo.getBaseUriBuilder()
                .path("articles")
                .path(t.getId().toString())
                .build();

        return Response.ok(new JsonPaginationDto<>(articles, generator, uriInfo)).build();
    }

    @GET
    @Path("/{name}/subscriptions")
    public Response subscribed(@PathParam("name") final String name) {
        final Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        final boolean subscribed = cs.userIsInCommunity(us.getCurrentUser(), community);

        if (subscribed) {
            return Response.ok().build();
        } else {
            // Not an error per se, so don't throw with NotFoundException
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @PUT
    @Path("/{name}/subscriptions")
    public Response subscribe(@PathParam("name") final String name) {
        final Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        if (!cs.userIsInCommunity(us.getCurrentUser(), community)) {
            us.followCommunity(us.getCurrentUser(), community);
        }

        return Response.created(uriInfo.getAbsolutePath()).build();
    }

    @DELETE
    @Path("/{name}/subscriptions")
    public Response unsubscribe(@PathParam("name") final String name) {
        final Community community = cs.findByName(name);

        if (community == null) {
            throw new NotFoundException("Community");
        }

        if (cs.userIsInCommunity(us.getCurrentUser(), community)) {
            us.unfollowCommunity(us.getCurrentUser(), community);
        }

        return Response.noContent().build();
    }
}
