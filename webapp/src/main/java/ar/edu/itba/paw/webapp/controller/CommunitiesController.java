package ar.edu.itba.paw.webapp.controller;

import javax.validation.Valid;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.CommunityService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.controller.cache.Cache;
import ar.edu.itba.paw.webapp.controller.responses.PaginatedResponse;
import ar.edu.itba.paw.webapp.dto.input.CommunityDto;
import ar.edu.itba.paw.webapp.dto.input.PaginationDto;
import ar.edu.itba.paw.webapp.dto.output.JsonCommunityDto;
import ar.edu.itba.paw.webapp.dto.output.JsonCommunityMetaDto;

@Component
@Path("communities")
public class CommunitiesController {
    @Autowired
    private CommunityService cs;

    @Autowired
    private UserService us;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/")
    @Produces(JsonCommunityDto.LIST_TYPE)
    public Response list(@BeanParam @Valid PaginationDto page) {
        final var community = cs.getAllCommunitiesPaginated(page.getStart(), page.getLimit());
        return PaginatedResponse.ok(JsonCommunityDto.page(community, uriInfo), community, uriInfo)
                .cacheControl(new Cache().day())
                .build();
    }

    @GET
    @Path("/{name}")
    @Produces(JsonCommunityDto.TYPE)
    public Response get(@PathParam("name") final String name) {
        final var community = cs.getOpenByName(name);

        return Response.ok(new JsonCommunityDto(community, uriInfo)).cacheControl(new Cache().day()).build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(JsonCommunityDto.TYPE)
    public Response create(@BeanParam @Valid final CommunityDto form) {
        final var community = cs.create(
                us.getCurrentUser(),
                form.getName(),
                form.getImage(),
                form.getTags(),
                form.getDescription());

        final var uri = uriInfo.getAbsolutePathBuilder().path(community.getCommunity()).build();

        return Response.created(uri).entity(new JsonCommunityDto(community, uriInfo)).build();
    }

    @DELETE
    @Path("/{name}")
    public Response delete(@PathParam("name") final String name) {
        final var community = cs.getByName(name);

        cs.closeCommunity(community);

        return Response.noContent().build();
    }

    @GET
    @Path("/{name}/metadata")
    @Produces(JsonCommunityMetaDto.TYPE)
    public Response meta(@PathParam("name") final String name) {
        final var community = cs.getByName(name);

        return Response.ok(new JsonCommunityMetaDto(community)).cacheControl(new Cache().metadata()).build();
    }

    @GET
    @Path("/{name}/subscriptions")
    @PreAuthorize("#username == authentication.principal.user.username")
    public Response subscribed(
            @QueryParam("username") String username,
            @PathParam("name") final String name) {
        final var user = us.getByUsername(username);

        if (user == null)
            throw new NotFoundException("user");

        final var community = cs.getByName(name);

        if (community == null)
            throw new NotFoundException("community");

        final var subscribed = cs.userIsInCommunity(user, community);

        if (subscribed) {
            return Response.noContent().build();
        } else {
            // Not an error per se, so don't throw with NotFoundException
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @PUT
    @Path("/{name}/subscriptions")
    @PreAuthorize("#username == authentication.principal.user.username")
    public Response subscribe(
            @QueryParam("username") String username,
            @PathParam("name") final String name) {
        final var user = us.getByUsername(username);

        if (user == null)
            throw new NotFoundException("user");

        final var community = cs.getByName(name);

        if (community == null)
            throw new NotFoundException("community");

        us.subscribe(user, community);

        return Response.created(uriInfo.getRequestUri()).build();
    }

    @DELETE
    @Path("/{name}/subscriptions")
    @PreAuthorize("#username == authentication.principal.user.username")
    public Response unsubscribe(
            @QueryParam("username") String username,
            @PathParam("name") final String name) {
        final var user = us.getByUsername(username);

        if (user == null)
            throw new NotFoundException("user");

        final var community = cs.getByName(name);

        if (community == null)
            throw new NotFoundException("community");

        us.unsubscribe(user, community);

        return Response.noContent().build();
    }
}
