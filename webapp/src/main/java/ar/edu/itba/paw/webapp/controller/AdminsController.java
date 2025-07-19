package ar.edu.itba.paw.webapp.controller;

import java.net.URI;
import java.util.List;

import javax.validation.Valid;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.PATCH;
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

import ar.edu.itba.paw.models.Pagination;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.controller.responses.PaginatedResponse;
import ar.edu.itba.paw.webapp.dto.input.PaginationDto;
import ar.edu.itba.paw.webapp.dto.output.JsonPaginationDto;
import ar.edu.itba.paw.webapp.dto.output.JsonUriArrayDto;

@Component
@Path("admins")
public class AdminsController {
    @Autowired
    private UserService us;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/users")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response list(
            @BeanParam @Valid PaginationDto page,
            @DefaultValue("_") @QueryParam("filter") final String role,
            @DefaultValue("") @QueryParam("search") String search) {
        if (search.isBlank()) {
            final Pagination<User> users = switch (role) {
                case "blocked" -> us.getAllBlockedUsersPaginated(page.getStart(), page.getLimit());
                default -> us.getAllUsersPaginated(page.getStart(), page.getLimit());
            };

            final JsonPaginationDto.URIGenerator<User> generator = u -> uriInfo.getBaseUriBuilder()
                    .path("users").path(u.getUsername()).build();

            return PaginatedResponse.ok(users, generator, uriInfo).build();
        }

        final List<User> users = us.searchUsersByText(search);
        final List<URI> uris = users.stream()
                .map(u -> uriInfo.getBaseUriBuilder().path("users").path(u.getUsername()).build())
                .toList();

        return Response.ok(new JsonUriArrayDto(uris)).build();
    }

    @PATCH
    @Path("/users/{username}/admin")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response promote(@PathParam("username") String username) {
        final User user = us.findByUsername(username);

        if (user == null) {
            throw new NotFoundException("User");
        }

        if (user.isAdmin()) {
            us.removeAdmin(user);
            return Response.ok("removed").build();
        }

        us.makeAdmin(user);
        return Response.ok("added").build();
    }

    @PATCH
    @Path("/users/{username}/block")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response block(@PathParam("username") String username) {
        final User user = us.findByUsername(username);

        if (user == null) {
            throw new NotFoundException("User");
        }

        if (user.isBlocked()) {
            us.unblockUser(user);
            return Response.ok("removed").build();
        }

        us.blockUser(user);
        return Response.ok("added").build();
    }
}
