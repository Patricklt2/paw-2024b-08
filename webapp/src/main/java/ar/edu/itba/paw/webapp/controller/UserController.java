package ar.edu.itba.paw.webapp.controller;

import java.net.URI;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.ws.rs.BeanParam;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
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

import ar.edu.itba.paw.models.Languages;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.dto.input.UserDto;

@Component
@Path("users")
public class UserController {
    @Autowired
    private UserService us;

    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response topUsers(@Min(1) @Max(100) @DefaultValue("3") @QueryParam("limit") int limit) {
        final List<URI> users = us.getAllUsersPaginatedScore(0, limit).getContent().stream()
                .map(u -> uriInfo.getAbsolutePathBuilder().path(u.getId().toString()).build()).toList();

        return Response.ok(users).build();
    }

    @GET
    @Path("/{username}")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response getUser(@PathParam("username") String username) {
        final User user = us.findByUsername(username);

        if (user == null) {
            throw new NotFoundException("User not found");
        }

        return Response.ok(user).build();
    }

    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA_VALUE)
    @Produces(MediaType.TEXT_PLAIN_VALUE)
    public Response createUser(@BeanParam @Valid UserDto form) {
        final User user = us.create(form.getEmail(), form.getPassword(),
                Languages.Type.fromLanguageCode(form.getLanguage()).get());

        return Response.created(uriInfo.getAbsolutePathBuilder().path(user.getId().toString()).build())
                .entity(user.getUsername()).build();
    }
}
